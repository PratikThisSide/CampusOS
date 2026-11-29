package com.campus.erp.ai.tool;

import com.campus.erp.knowledge.KnowledgeRetrievalService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class SearchKnowledgeBaseTool implements Tool {

    private final KnowledgeRetrievalService retrievalService;

    public SearchKnowledgeBaseTool(KnowledgeRetrievalService retrievalService) {
        this.retrievalService = retrievalService;
    }

    @Override
    public String getName() {
        return "searchKnowledgeBase";
    }

    @Override
    public String getDescription() {
        return "Searches institutional documents, academic regulations, attendance policies, examination guidelines, circulars, and handbooks using semantic vector retrieval. Input: {\"query\":\"string\", \"topK\":3} (topK optional, 1-10, default 3). Use when answering questions about university policies, rules, deadlines, and regulations.";
    }

    @Override
    public String getInputSchema() {
        return "{\"query\":\"string\", \"topK\":3}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public String validateInput(JsonNode input) {
        if (input == null || input.isNull() || input.isEmpty()) {
            return "Input object with 'query' field is required.";
        }
        if (!input.has("query") || input.get("query").isNull() || input.get("query").asText("").isBlank()) {
            return "'query' field is required and cannot be blank.";
        }
        String query = input.get("query").asText("").trim();
        if (query.length() > 500) {
            return "'query' exceeds maximum allowed length of 500 characters.";
        }
        if (input.has("topK")) {
            if (!input.get("topK").isNumber() || !input.get("topK").canConvertToInt()) {
                return "'topK' must be an integer.";
            }
            int topK = input.get("topK").asInt();
            if (topK < 1 || topK > 10) {
                return "'topK' must be between 1 and 10.";
            }
        }
        if (input.has("sql") || input.has("SELECT") || input.has("DROP") || input.has("table")) {
            return "Invalid input fields.";
        }
        return null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        String validation = validateInput(input);
        if (validation != null) {
            return ToolResult.invalidInput(validation);
        }
        if (!isAuthorized(context, input)) {
            return ToolResult.unauthorized("Authentication required to search institutional documents.");
        }

        String query = input.get("query").asText("").trim();
        int topK = (input.has("topK") && input.get("topK").isNumber()) ? input.get("topK").asInt() : 3;

        try {
            var matches = retrievalService.search(query, topK, 0.60, null, context.principal());
            var data = new LinkedHashMap<String, Object>();
            data.put("query", query);
            data.put("count", matches.size());

            List<Map<String, Object>> resultsList = new ArrayList<>();
            for (var m : matches) {
                var item = new LinkedHashMap<String, Object>();
                item.put("chunkId", m.chunkId().toString());
                item.put("documentId", m.documentId().toString());
                item.put("title", m.documentTitle());
                item.put("documentType", m.documentType());
                item.put("page", m.pageNumber());
                item.put("section", m.section());
                item.put("similarity", m.similarity());
                item.put("content", m.content());
                resultsList.add(item);
            }
            data.put("results", resultsList);

            if (matches.isEmpty()) {
                data.put("message", "No relevant institutional documents found for the given query.");
            }
            return ToolResult.success(data);
        } catch (Exception e) {
            return ToolResult.error("Knowledge base search failed: " + e.getMessage());
        }
    }
}
