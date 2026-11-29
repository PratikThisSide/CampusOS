package com.campus.erp.ai;

import com.campus.erp.ai.dto.AiChatRequest;
import com.campus.erp.ai.dto.AiChatResponse;
import com.campus.erp.ai.llm.LlmProvider;
import com.campus.erp.ai.tool.Tool;
import com.campus.erp.ai.tool.ToolContext;
import com.campus.erp.ai.tool.ToolRegistry;
import com.campus.erp.ai.tool.ToolResult;
import com.campus.erp.auth.SecurityUser;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class AiChatService {

    private static final Logger log = LoggerFactory.getLogger(AiChatService.class);
    private static final String UNAVAILABLE_ANSWER = "AI service is currently unavailable. The campus ERP is fully operational — please try again in a moment.";
    private static final int MAX_TOOL_CALLS = 3;

    private final AiService aiService;
    private final AiProperties properties;
    private final ToolRegistry toolRegistry;
    private final ObjectMapper objectMapper;

    public AiChatService(AiService aiService, AiProperties properties, ToolRegistry toolRegistry, ObjectMapper objectMapper) {
        this.aiService = aiService;
        this.properties = properties;
        this.toolRegistry = toolRegistry;
        this.objectMapper = objectMapper;
    }

    public AiChatResponse chat(AiChatRequest request, SecurityUser principal) {
        long start = System.currentTimeMillis();
        String roleName = principal != null ? principal.getRole().name() : "UNKNOWN";
        String cleanCtx = AiPromptBuilder.sanitizePageContext(request.pageContext());
        String userMessage = AiPromptBuilder.buildUserMessage(request.message(), request.pageContext());

        log.info("AI chat request — user={}, role={}, pageContext={}, provider={}, model={}",
            principal != null ? principal.getUsername() : "anonymous",
            roleName, cleanCtx, aiService.getName(), properties.getModel());

        if (!aiService.isAvailable()) {
            long latency = System.currentTimeMillis() - start;
            log.warn("AI chat — provider unavailable (provider={}, model={})", aiService.getName(), properties.getModel());
            String status = aiService.getStatusMessage();
            String answer;
            String error;
            if (!properties.isEnabled()) {
                answer = "Gemini AI is disabled. Set AI_ENABLED=true in the backend environment to enable it.";
                error = "ai_disabled";
            } else if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
                answer = "Gemini API key is not configured. Set GEMINI_API_KEY in the backend environment.";
                error = "gemini_not_configured";
            } else {
                answer = status == null || status.isBlank() ? UNAVAILABLE_ANSWER : status + ". Check Gemini model access, quota, and backend network connectivity.";
                error = "provider_unavailable";
            }
            return AiChatResponse.failure(answer, aiService.getName(), properties.getModel(), latency, error);
        }

        String toolDesc = toolRegistry.describeForPrompt();
        String systemPrompt = AiPromptBuilder.buildSystemPromptWithTools(
            principal != null ? principal.getRole() : null, request.pageContext(), toolDesc);

        ToolContext toolContext = new ToolContext(principal);

        // Phase 1: Ask LLM if it needs tools
        LlmProvider.ChatRequest firstReq = new LlmProvider.ChatRequest(systemPrompt, userMessage);
        LlmProvider.LlmResponse firstRes;
        try {
            firstRes = aiService.chat(firstReq);
        } catch (Exception e) {
            long latency = System.currentTimeMillis() - start;
            log.error("AI chat — provider exception: {}", e.getMessage());
            return AiChatResponse.failure(UNAVAILABLE_ANSWER, aiService.getName(), properties.getModel(), latency, "provider_exception");
        }

        if (!firstRes.success() || firstRes.content() == null || firstRes.content().isBlank()) {
            long latency = firstRes.latencyMs() > 0 ? firstRes.latencyMs() : (System.currentTimeMillis() - start);
            log.warn("AI chat — provider failure: {}", firstRes.error());
            String err = firstRes.error() != null ? firstRes.error() : "provider_failure";
            boolean isTimeout = err.toLowerCase().contains("timeout");
            String safeAnswer = isTimeout ? "AI service timed out. Please retry with a shorter message." : UNAVAILABLE_ANSWER;
            String model = firstRes.model() != null && !firstRes.model().isBlank() ? firstRes.model() : properties.getModel();
            return AiChatResponse.failure(safeAnswer, aiService.getName(), model, latency, err);
        }

        // Try to parse tool calls from LLM response
        List<ToolResult> toolResults = new ArrayList<>();
        List<AiChatResponse.Source> sources = new ArrayList<>();
        String firstContent = firstRes.content().trim();

        // Loop for up to MAX_TOOL_CALLS tool calls (LLM-driven)
        String llmContent = firstContent;
        LlmProvider.LlmResponse currentRes = firstRes;
        int toolCalls = 0;
        List<String> executedToolNames = new ArrayList<>();

        // Also fallback to keyword detection if LLM didn't return tool JSON but message clearly needs data
        List<String> keywordTools = detectToolsViaKeywords(userMessage);
        boolean usedKeywordFallback = false;

        while (toolCalls < MAX_TOOL_CALLS) {
            var toolCall = parseToolCall(llmContent);
            if (toolCall.isEmpty()) {
                // No tool call in LLM output — try keyword fallback only on first iteration
                if (toolCalls == 0 && !keywordTools.isEmpty() && toolResults.isEmpty()) {
                    // Execute keyword-detected tools deterministically
                    for (String toolName : keywordTools) {
                        if (toolCalls >= MAX_TOOL_CALLS) break;
                        var toolOpt = toolRegistry.get(toolName);
                        if (toolOpt.isEmpty()) continue;
                        Tool tool = toolOpt.get();
                        JsonNode args;
                        if ("searchKnowledgeBase".equals(toolName)) {
                            args = objectMapper.createObjectNode().put("query", userMessage).put("topK", 3);
                        } else if ("getInstitutionalPolicy".equals(toolName)) {
                            args = objectMapper.createObjectNode().put("topic", "attendance");
                        } else if ("getAtRiskStudents".equals(toolName) || "getRecentAttendanceSessions".equals(toolName)) {
                            args = objectMapper.createObjectNode().put("limit", 5);
                        } else {
                            args = objectMapper.createObjectNode();
                        }
                        if (!tool.isAuthorized(toolContext, args)) {
                            toolResults.add(ToolResult.unauthorized("You are not authorized to access this information."));
                            executedToolNames.add(toolName + ":UNAUTHORIZED");
                        } else {
                            String validation = tool.validateInput(args);
                            if (validation != null) {
                                toolResults.add(ToolResult.invalidInput(validation));
                                executedToolNames.add(toolName + ":INVALID");
                            } else {
                                ToolResult tr = tool.execute(toolContext, args);
                                toolResults.add(tr);
                                executedToolNames.add(toolName + ":" + tr.status());
                                if (tr.isSuccess()) {
                                    extractSources(toolName, tr, sources);
                                }
                            }
                        }
                        toolCalls++;
                        usedKeywordFallback = true;
                    }
                    if (!toolResults.isEmpty()) {
                        // After keyword tools, generate final answer via LLM with tool results
                        break;
                    }
                }
                break;
            }

            // LLM requested a tool
            String toolName = toolCall.get().toolName();
            JsonNode args = toolCall.get().args();
            var toolOpt = toolRegistry.get(toolName);
            ToolResult tr;
            if (toolOpt.isEmpty()) {
                log.warn("AI chat — unknown tool requested: {}", toolName);
                tr = ToolResult.error("Unknown tool: " + toolName);
                toolResults.add(tr);
                executedToolNames.add(toolName + ":UNKNOWN");
                toolCalls++;
            } else {
                Tool tool = toolOpt.get();
                if (!tool.isAuthorized(toolContext, args)) {
                    log.warn("AI chat — tool unauthorized: {} for user {}", toolName, toolContext.getUsername());
                    tr = ToolResult.unauthorized("You are not authorized to access this information.");
                    toolResults.add(tr);
                    executedToolNames.add(toolName + ":UNAUTHORIZED");
                    toolCalls++;
                } else {
                    String validation = tool.validateInput(args);
                    if (validation != null) {
                        tr = ToolResult.invalidInput(validation);
                        toolResults.add(tr);
                        executedToolNames.add(toolName + ":INVALID");
                        toolCalls++;
                    } else {
                        try {
                            tr = tool.execute(toolContext, args);
                        } catch (Exception e) {
                            log.error("AI chat — tool execution failed: {}", e.getMessage(), e);
                            tr = ToolResult.error("Tool execution failed: " + e.getMessage());
                        }
                        toolResults.add(tr);
                        executedToolNames.add(toolName + ":" + tr.status());
                        if (tr.isSuccess()) {
                            extractSources(toolName, tr, sources);
                        }
                        toolCalls++;
                    }
                }
            }
            log.info("AI chat — tool executed: {} status={} user={}", toolName, tr.status(), toolContext.getUsername());

            if (toolCalls >= MAX_TOOL_CALLS) break;

            // Build follow-up prompt with tool result and ask for grounded final answer
            String toolResultJson;
            try {
                toolResultJson = objectMapper.writeValueAsString(tr);
            } catch (Exception e) {
                toolResultJson = tr.toString();
            }

            String followUp;
            if ("searchKnowledgeBase".equals(toolName)) {
                followUp = "Tool searchKnowledgeBase returned the following institutional document excerpts:\n" + toolResultJson
                        + "\n\nAnswer the original question: \"" + userMessage + "\" strictly using these institutional excerpts."
                        + " Cite the document title and page when available. If the excerpts do not contain sufficient information, state that sufficient institutional information could not be found. Do not invent facts.";
            } else {
                followUp = "Tool " + toolName + " returned: " + toolResultJson
                        + "\nUse this to answer the original user question: \"" + userMessage + "\". If the tool was unauthorized or not found, explain politely without revealing other data. Be concise.";
            }

            LlmProvider.ChatRequest followReq = new LlmProvider.ChatRequest(systemPrompt, followUp);
            try {
                currentRes = aiService.chat(followReq);
            } catch (Exception e) {
                long latency = System.currentTimeMillis() - start;
                return AiChatResponse.failure(UNAVAILABLE_ANSWER, aiService.getName(), properties.getModel(), latency, "provider_exception");
            }
            if (!currentRes.success() || currentRes.content() == null || currentRes.content().isBlank()) {
                break;
            }
            llmContent = currentRes.content().trim();

            if (parseToolCall(llmContent).isEmpty()) {
                // Final answer reached
                long latency = System.currentTimeMillis() - start;
                String model = currentRes.model() != null && !currentRes.model().isBlank() ? currentRes.model() : properties.getModel();
                log.info("AI chat — success with tools {} provider={}, model={}, latencyMs={}", executedToolNames, aiService.getName(), model, latency);
                return new AiChatResponse(currentRes.content(), sources, List.of(), new AiChatResponse.Metadata(aiService.getName(), model, latency, true, null));
            }
        }

        // If tools were executed, synthesize final grounded answer via LLM
        if (!toolResults.isEmpty()) {
            String combinedResults = "";
            try {
                combinedResults = objectMapper.writeValueAsString(toolResults);
            } catch (Exception e) {
                combinedResults = toolResults.toString();
            }
            String finalPrompt = "You have these ERP / Institutional Knowledge tool results:\n" + combinedResults
                    + "\n\nAnswer the original question: \"" + userMessage + "\" concisely using this data."
                    + " For policy and regulations, cite the source document title and page. If information is not found, state that sufficient institutional information could not be found. Do not invent numbers or policies.";
            LlmProvider.ChatRequest finalReq = new LlmProvider.ChatRequest(systemPrompt, finalPrompt);
            LlmProvider.LlmResponse finalRes;
            try {
                finalRes = aiService.chat(finalReq);
            } catch (Exception e) {
                long latency = System.currentTimeMillis() - start;
                return AiChatResponse.failure(UNAVAILABLE_ANSWER, aiService.getName(), properties.getModel(), latency, "provider_exception");
            }
            if (!finalRes.success() || finalRes.content() == null || finalRes.content().isBlank()) {
                long latency = System.currentTimeMillis() - start;
                String model = finalRes.model() != null && !finalRes.model().isBlank() ? finalRes.model() : properties.getModel();
                String error = finalRes.error() != null ? finalRes.error() : "gemini_followup_failed";
                log.warn("Gemini follow-up failed after tools {}; returning an explicit failure", executedToolNames);
                return AiChatResponse.failure(UNAVAILABLE_ANSWER, aiService.getName(), model, latency, error);
            }
            long latency = System.currentTimeMillis() - start;
            String model = finalRes.model() != null && !finalRes.model().isBlank() ? finalRes.model() : properties.getModel();
            log.info("AI chat — tool synthesis success, tools={}", executedToolNames);
            return new AiChatResponse(finalRes.content(), sources, List.of(), new AiChatResponse.Metadata(aiService.getName(), model, latency, true, null));
        }

        // No tools needed — return first LLM answer directly
        if (toolResults.isEmpty()) {
            long latency = System.currentTimeMillis() - start;
            String model = firstRes.model() != null && !firstRes.model().isBlank() ? firstRes.model() : properties.getModel();
            log.info("AI chat — success no tools provider={}, model={}, latencyMs={}", aiService.getName(), model, latency);
            return AiChatResponse.ok(firstRes.content(), aiService.getName(), model, latency);
        }

        // Fallback
        long latency = System.currentTimeMillis() - start;
        return AiChatResponse.failure(UNAVAILABLE_ANSWER, aiService.getName(), properties.getModel(), latency, "gemini_tool_cycle_incomplete");
    }

    private void extractSources(String toolName, ToolResult tr, List<AiChatResponse.Source> sources) {
        if ("searchKnowledgeBase".equals(toolName) && tr.data() instanceof Map map) {
            Object resultsObj = map.get("results");
            if (resultsObj instanceof List<?> list) {
                for (Object item : list) {
                    if (item instanceof Map itemMap) {
                        String title = (String) itemMap.get("title");
                        Object pageObj = itemMap.get("page");
                        String page = pageObj != null ? pageObj.toString() : "1";
                        String section = (String) itemMap.get("section");
                        String chunkId = (String) itemMap.get("chunkId");
                        sources.add(new AiChatResponse.Source(
                                title != null ? title : "Institutional Knowledge",
                                section != null ? section : "Institutional Knowledge",
                                page,
                                chunkId != null ? chunkId : ""
                        ));
                    }
                }
            }
        } else {
            String title = switch (toolName) {
                case "getMyAttendance" -> "Attendance";
                case "getInstitutionalPolicy" -> "Attendance Policy";
                case "getAtRiskStudents" -> "At-Risk Students";
                case "getDepartmentAttendance" -> "Department Attendance";
                case "getRecentAttendanceSessions" -> "Recent Sessions";
                case "getTimetableSchedule" -> "Academic Timetable";
                case "detectTimetableClashes" -> "Timetable Conflict Analysis";
                case "getStudentAcademicPerformance" -> "Student Academic Transcript";
                case "getCoursePerformance" -> "Course Academic Analytics";
                case "getExamStatisticsTool", "getExamStatistics" -> "Exam Statistics";
                case "getAcademicRiskStudents" -> "Academic Risk Intelligence";
                case "getStudentResultHistory" -> "Student Semester Trend";
                case "getGradeDistribution" -> "Grade Distribution";
                case "getStudentFeeSummary" -> "Student Fee Summary";
                case "getOutstandingFees" -> "Outstanding Fee Details";
                case "getPaymentHistory" -> "Payment & Receipt History";
                case "getFinanceDashboard" -> "Finance Intelligence Dashboard";
                case "getOverdueStudents" -> "Overdue Fee Radar";
                case "getCollectionTrend" -> "Fee Collection Trajectory";
                case "getFeeCategoryBreakdown" -> "Fee Category Breakdown";
                case "getScholarshipSummary" -> "Scholarships & Concessions";
                case "getStudentPlacementSummary" -> "Student Career & Placement Profile";
                case "checkPlacementEligibility" -> "Placement Eligibility Check";
                case "getUpcomingPlacementDrives" -> "Upcoming Campus Placement Drives";
                case "getPlacementDashboard" -> "Placement Intelligence Dashboard";
                case "getStudentReadinessAnalysis" -> "AI Placement Readiness Analysis";
                case "getPlacedStudentsSummary" -> "Placed Students Roster";
                case "getDepartmentPlacementStats" -> "Department Placement Statistics";
                case "getCompanyDriveDetails" -> "Placement Drive Details";
                case "getCampusOverview" -> "Campus Overview & Metrics";
                default -> toolName;
            };
            String section = "getInstitutionalPolicy".equals(toolName) ? "ERP_POLICY" : "ERP_DATA";
            sources.add(new AiChatResponse.Source(title, section, "1", toolName));
        }
    }

    private record ToolCall(String toolName, JsonNode args) {}

    private java.util.Optional<ToolCall> parseToolCall(String content) {
        if (content == null) return java.util.Optional.empty();
        String trimmed = content.trim();
        if (!trimmed.contains("\"tool\"")) return java.util.Optional.empty();
        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start < 0 || end < 0 || end <= start) return java.util.Optional.empty();
        String jsonPart = trimmed.substring(start, end + 1);
        try {
            JsonNode node = objectMapper.readTree(jsonPart);
            if (!node.has("tool")) return java.util.Optional.empty();
            String name = node.get("tool").asText();
            JsonNode args = node.has("args") ? node.get("args") : objectMapper.createObjectNode();
            if (args == null || args.isNull()) args = objectMapper.createObjectNode();
            if (toolRegistry.get(name).isEmpty()) return java.util.Optional.empty();
            return java.util.Optional.of(new ToolCall(name, args));
        } catch (Exception e) {
            return java.util.Optional.empty();
        }
    }

    private List<String> detectToolsViaKeywords(String message) {
        if (message == null) return List.of();
        String lower = message.toLowerCase();
        List<String> tools = new ArrayList<>();

        if (lower.contains("my attendance") || lower.contains("my attendence") || (lower.contains("attendance") && lower.contains("my")) || lower.contains("am i at risk") || lower.contains("why am i at risk")) {
            tools.add("getMyAttendance");
        }
        if (lower.contains("regulation") || lower.contains("handbook") || lower.contains("circular") || lower.contains("guideline") || lower.contains("leave") || lower.contains("revaluation") || lower.contains("admission") || lower.contains("internship") || lower.contains("syllabus") || lower.contains("criteria") || lower.contains("rule") || lower.contains("rules") || lower.contains("document") || lower.contains("documents") || lower.contains("code of conduct")) {
            if (!tools.contains("searchKnowledgeBase")) tools.add("searchKnowledgeBase");
        }
        if (lower.contains("policy") || lower.contains("requirement") || lower.contains("minimum required") || lower.contains("threshold")) {
            if (!tools.contains("searchKnowledgeBase")) tools.add("searchKnowledgeBase");
            if (!tools.contains("getInstitutionalPolicy")) tools.add("getInstitutionalPolicy");
        }
        if (lower.contains("academically at risk") || lower.contains("academic risk") || (lower.contains("failed") && lower.contains("students")) || lower.contains("probation") || lower.contains("failing")) {
            if (!tools.contains("getAcademicRiskStudents")) tools.add("getAcademicRiskStudents");
        } else if (lower.contains("at risk") || lower.contains("at-risk") || lower.contains("low attendance") || lower.contains("below threshold") || lower.contains("students at risk") || lower.contains("attendance intervention") || lower.contains("attendance risk") || (lower.contains("which students") && lower.contains("risk"))) {
            if (!tools.contains("getAtRiskStudents")) tools.add("getAtRiskStudents");
        }
        if (lower.contains("campus overview") || lower.contains("how many students") || lower.contains("total students") || lower.contains("enrolled students") || lower.contains("student count") || lower.contains("about campusos") || lower.contains("erp project") || lower.contains("overview") || lower.contains("tell me about the project") || lower.contains("tell me about this erp")) {
            if (!tools.contains("getCampusOverview")) tools.add("getCampusOverview");
            if (!tools.contains("searchKnowledgeBase")) tools.add("searchKnowledgeBase");
        }
        if ((lower.contains("department") && lower.contains("attendance")) || lower.contains("department attendance") || lower.contains("how is attendance in my department") || lower.contains("departments have low")) {
            if (!tools.contains("getDepartmentAttendance")) tools.add("getDepartmentAttendance");
        }
        if (lower.contains("recent attendance") || lower.contains("recent sessions") || lower.contains("recent classes") || lower.contains("show me recent")) {
            if (!tools.contains("getRecentAttendanceSessions")) tools.add("getRecentAttendanceSessions");
        }
        if (lower.contains("my attendance") && (lower.contains("minimum") || lower.contains("requirement") || lower.contains("threshold"))) {
            if (!tools.contains("getMyAttendance")) tools.add(0, "getMyAttendance");
            if (!tools.contains("getInstitutionalPolicy")) tools.add("getInstitutionalPolicy");
        }
        if (lower.contains("how many") && lower.contains("at risk") && lower.contains("department")) {
            if (!tools.contains("getAtRiskStudents")) tools.add("getAtRiskStudents");
            if (!tools.contains("getDepartmentAttendance")) tools.add("getDepartmentAttendance");
        }
        if (lower.contains("timetable") || lower.contains("time table") || lower.contains("schedule") || lower.contains("my class") || lower.contains("next class") || lower.contains("classes today") || lower.contains("classroom utilization") || lower.contains("utilization")) {
            if (!tools.contains("getTimetableSchedule")) tools.add("getTimetableSchedule");
        }
        if (lower.contains("conflict") || lower.contains("clash") || lower.contains("double booking") || lower.contains("double-booked") || lower.contains("timetable conflicts") || lower.contains("schedule conflict")) {
            if (!tools.contains("detectTimetableClashes")) tools.add("detectTimetableClashes");
        }
        if (lower.contains("my result") || lower.contains("my results") || lower.contains("my grade") || lower.contains("my grades") || lower.contains("my sgpa") || lower.contains("my cgpa") || lower.contains("my transcript") || lower.contains("my marks") || lower.contains("show my marks")) {
            if (!tools.contains("getStudentAcademicPerformance")) tools.add("getStudentAcademicPerformance");
        }
        if (lower.contains("grade distribution") || lower.contains("grades in") || lower.contains("how many passed") || lower.contains("how many failed") || lower.contains("performance in")) {
            if (!tools.contains("getCoursePerformance")) tools.add("getCoursePerformance");
        }
        if (lower.contains("exam schedule") || lower.contains("upcoming exams") || lower.contains("midterm") || lower.contains("final exam") || lower.contains("exam stats") || lower.contains("examination deadline") || lower.contains("examination deadlines") || lower.contains("exam deadline")) {
            if (!tools.contains("getExamStatistics")) tools.add("getExamStatistics");
        }
        // Finance Tools
        if (lower.contains("how much do i owe") || lower.contains("my fee") || lower.contains("my fees") || lower.contains("fee summary") || lower.contains("my balance") || lower.contains("fee balance") || lower.contains("how much have i paid")) {
            if (!tools.contains("getStudentFeeSummary")) tools.add("getStudentFeeSummary");
        }
        if (lower.contains("outstanding fee") || lower.contains("pending fee") || lower.contains("unpaid fee") || lower.contains("unpaid invoice") || lower.contains("next fee due")) {
            if (!tools.contains("getOutstandingFees")) tools.add("getOutstandingFees");
        }
        if (lower.contains("payment history") || lower.contains("my receipts") || lower.contains("receipt") || lower.contains("transaction history")) {
            if (!tools.contains("getPaymentHistory")) tools.add("getPaymentHistory");
        }
        if (lower.contains("total collected") || lower.contains("finance dashboard") || lower.contains("university collected") || lower.contains("collection rate") || lower.contains("total billed")) {
            if (!tools.contains("getFinanceDashboard")) tools.add("getFinanceDashboard");
        }
        if (lower.contains("overdue students") || lower.contains("defaulters") || lower.contains("students overdue") || lower.contains("fee overdue")) {
            if (!tools.contains("getOverdueStudents")) tools.add("getOverdueStudents");
        }
        if (lower.contains("collection trend") || lower.contains("monthly collection") || lower.contains("revenue trend") || lower.contains("collection trends")) {
            if (!tools.contains("getCollectionTrend")) tools.add("getCollectionTrend");
        }
        if (lower.contains("fee category") || lower.contains("tuition collected") || lower.contains("hostel fee") || lower.contains("category breakdown")) {
            if (!tools.contains("getFeeCategoryBreakdown")) tools.add("getFeeCategoryBreakdown");
        }
        if (lower.contains("scholarship") || lower.contains("scholarships") || lower.contains("concession") || lower.contains("fee waiver")) {
            if (!tools.contains("getScholarshipSummary")) tools.add("getScholarshipSummary");
        }
        // Placement Tools
        if (lower.contains("my placement") || lower.contains("placement summary") || lower.contains("am i placed") || lower.contains("my offers") || lower.contains("my job offers")) {
            if (!tools.contains("getStudentPlacementSummary")) tools.add("getStudentPlacementSummary");
        }
        if (lower.contains("eligible for drive") || lower.contains("check eligibility") || lower.contains("am i eligible") || lower.contains("drive eligibility")) {
            if (!tools.contains("checkPlacementEligibility")) tools.add("checkPlacementEligibility");
        }
        if (lower.contains("upcoming drives") || lower.contains("placement drives") || lower.contains("campus drives") || lower.contains("companies coming") || lower.contains("recruitment drives")) {
            if (!tools.contains("getUpcomingPlacementDrives")) tools.add("getUpcomingPlacementDrives");
        }
        if (lower.contains("placement rate") || lower.contains("placement dashboard") || lower.contains("highest package") || lower.contains("average ctc") || lower.contains("placement percentage")) {
            if (!tools.contains("getPlacementDashboard")) tools.add("getPlacementDashboard");
        }
        if (lower.contains("readiness") || lower.contains("skill gap") || lower.contains("dsa score") || lower.contains("placement readiness") || lower.contains("how ready am i")) {
            if (!tools.contains("getStudentReadinessAnalysis")) tools.add("getStudentReadinessAnalysis");
        }
        if (lower.contains("placed students") || lower.contains("who got placed") || lower.contains("placed list") || lower.contains("placed roster")) {
            if (!tools.contains("getPlacedStudentsSummary")) tools.add("getPlacedStudentsSummary");
        }
        if (lower.contains("department placement") || lower.contains("cse placement") || lower.contains("ece placement") || lower.contains("branch placement")) {
            if (!tools.contains("getDepartmentPlacementStats")) tools.add("getDepartmentPlacementStats");
        }
        // Document Tools
        if (lower.contains("my document") || lower.contains("my documents") || lower.contains("my certificates") || lower.contains("uploaded documents") || lower.contains("my marksheets")) {
            if (!tools.contains("getMyDocumentSummary")) tools.add("getMyDocumentSummary");
        }
        if (lower.contains("document completeness") || lower.contains("how complete") || lower.contains("percentage of documents") || lower.contains("profile completion") || lower.contains("document profile")) {
            if (!tools.contains("getMyDocumentCompleteness")) tools.add("getMyDocumentCompleteness");
        }
        if (lower.contains("missing document") || lower.contains("missing documents") || lower.contains("what am i missing") || lower.contains("what documents am i missing") || lower.contains("documents do i need") || lower.contains("missing marksheet") || lower.contains("12th marksheet uploaded") || lower.contains("10th marksheet uploaded")) {
            if (!tools.contains("getMissingDocuments")) tools.add("getMissingDocuments");
        }
        if (lower.contains("document status") || lower.contains("verify document") || lower.contains("verification code") || lower.contains("bonafide issued") || lower.contains("certificate status")) {
            if (!tools.contains("getDocumentStatus")) tools.add("getDocumentStatus");
        }
        if (lower.contains("pending document") || lower.contains("pending requests") || lower.contains("pending certificates") || lower.contains("requests awaiting")) {
            if (!tools.contains("getPendingDocumentRequests")) tools.add("getPendingDocumentRequests");
        }
        if (lower.contains("student document profile") || (lower.contains("document profile") && (lower.contains("student") || lower.contains("stu-")))) {
            if (!tools.contains("getStudentDocumentProfile")) tools.add("getStudentDocumentProfile");
        }
        return tools;
    }

}

