package com.campus.erp.ai.tool;

import com.campus.erp.auth.UserRole;
import com.campus.erp.placement.PlacementOffer;
import com.campus.erp.placement.PlacementOfferRepository;
import com.campus.erp.placement.OfferStatus;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class GetPlacedStudentsSummaryTool implements Tool {

    private final PlacementOfferRepository offerRepository;

    public GetPlacedStudentsSummaryTool(PlacementOfferRepository offerRepository) {
        this.offerRepository = offerRepository;
    }

    @Override
    public String getName() {
        return "getPlacedStudentsSummary";
    }

    @Override
    public String getDescription() {
        return "Retrieves the roster of successfully placed students with their recruiting companies, job roles, and accepted CTC packages. Input: {}.";
    }

    @Override
    public String getInputSchema() {
        return "{}";
    }

    @Override
    public boolean isAuthorized(ToolContext context, JsonNode input) {
        return context != null && context.principal() != null;
    }

    @Override
    public ToolResult execute(ToolContext context, JsonNode input) {
        List<PlacementOffer> offers = offerRepository.findByStatus(OfferStatus.ACCEPTED);

        List<Map<String, Object>> list = new ArrayList<>();
        for (PlacementOffer o : offers) {
            Map<String, Object> map = new HashMap<>();
            map.put("studentName", o.getStudent().getFullName());
            map.put("enrollmentNo", o.getStudent().getEnrollmentNo());
            map.put("department", o.getStudent().getDepartment() != null ? o.getStudent().getDepartment().getName() : "Engineering");
            map.put("companyName", o.getCompany().getName());
            map.put("companyTier", o.getCompany().getTier().name());
            map.put("jobRole", o.getDrive().getJobRole());
            map.put("ctcLpa", o.getCtcLpa() + " LPA");
            map.put("joiningDate", o.getJoiningDate() != null ? o.getJoiningDate().toString() : "TBD");
            list.add(map);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalPlacedCount", list.size());
        result.put("placedStudents", list);

        return ToolResult.success(result);
    }
}
