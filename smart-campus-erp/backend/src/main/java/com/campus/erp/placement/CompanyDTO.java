package com.campus.erp.placement;

import java.time.Instant;
import java.util.UUID;

public class CompanyDTO {
    private UUID id;
    private String name;
    private String code;
    private CompanyTier tier;
    private String industry;
    private String website;
    private String contactEmail;
    private String contactPhone;
    private String logoUrl;
    private String description;
    private Instant createdAt;

    public CompanyDTO() {}

    public CompanyDTO(Company c) {
        this.id = c.getId();
        this.name = c.getName();
        this.code = c.getCode();
        this.tier = c.getTier();
        this.industry = c.getIndustry();
        this.website = c.getWebsite();
        this.contactEmail = c.getContactEmail();
        this.contactPhone = c.getContactPhone();
        this.logoUrl = c.getLogoUrl();
        this.description = c.getDescription();
        this.createdAt = c.getCreatedAt();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public CompanyTier getTier() { return tier; }
    public void setTier(CompanyTier tier) { this.tier = tier; }

    public String getIndustry() { return industry; }
    public void setIndustry(String industry) { this.industry = industry; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getLogoUrl() { return logoUrl; }
    public void setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
