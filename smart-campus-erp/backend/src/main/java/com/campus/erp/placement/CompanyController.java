package com.campus.erp.placement;

import com.campus.erp.auth.User;
import com.campus.erp.common.ResourceNotFoundException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/placement/companies")
public class CompanyController {

    private final CompanyRepository companyRepository;
    private final PlacementAuditLogRepository auditLogRepository;

    public CompanyController(CompanyRepository companyRepository, PlacementAuditLogRepository auditLogRepository) {
        this.companyRepository = companyRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @GetMapping
    public ResponseEntity<Page<CompanyDTO>> listCompanies(
            @RequestParam(required = false) CompanyTier tier,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PageRequest pageRequest = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "name"));
        Page<Company> result = tier != null
                ? companyRepository.findByTier(tier, pageRequest)
                : companyRepository.findAll(pageRequest);
        return ResponseEntity.ok(result.map(CompanyDTO::new));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CompanyDTO> getCompany(@PathVariable UUID id) {
        Company company = companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found: " + id));
        return ResponseEntity.ok(new CompanyDTO(company));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PRINCIPAL', 'HOD')")
    public ResponseEntity<CompanyDTO> createCompany(
            @Valid @RequestBody CreateCompanyRequest req,
            @AuthenticationPrincipal User actor) {
        Company company = new Company(
                req.getName(),
                req.getCode(),
                req.getTier(),
                req.getIndustry(),
                req.getWebsite(),
                req.getContactEmail(),
                req.getContactPhone(),
                req.getLogoUrl(),
                req.getDescription()
        );
        Company saved = companyRepository.save(company);

        auditLogRepository.save(new PlacementAuditLog(
                actor != null ? actor.getId() : null,
                actor != null ? actor.getUsername() : "system",
                "COMPANY",
                saved.getId(),
                "COMPANY_CREATED",
                null,
                saved.getName() + " (" + saved.getTier() + ")",
                "Company profile onboarded into placement registry"
        ));

        return ResponseEntity.status(HttpStatus.CREATED).body(new CompanyDTO(saved));
    }
}
