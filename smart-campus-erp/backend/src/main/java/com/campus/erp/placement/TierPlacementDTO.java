package com.campus.erp.placement;

public class TierPlacementDTO {
    private CompanyTier tier;
    private String tierLabel;
    private long totalDrives;
    private long totalOffers;
    private Double averageCtcLpa;

    public TierPlacementDTO() {}

    public TierPlacementDTO(CompanyTier tier, String tierLabel, long totalDrives, long totalOffers, Double averageCtcLpa) {
        this.tier = tier;
        this.tierLabel = tierLabel;
        this.totalDrives = totalDrives;
        this.totalOffers = totalOffers;
        this.averageCtcLpa = averageCtcLpa;
    }

    public CompanyTier getTier() { return tier; }
    public void setTier(CompanyTier tier) { this.tier = tier; }

    public String getTierLabel() { return tierLabel; }
    public void setTierLabel(String tierLabel) { this.tierLabel = tierLabel; }

    public long getTotalDrives() { return totalDrives; }
    public void setTotalDrives(long totalDrives) { this.totalDrives = totalDrives; }

    public long getTotalOffers() { return totalOffers; }
    public void setTotalOffers(long totalOffers) { this.totalOffers = totalOffers; }

    public Double getAverageCtcLpa() { return averageCtcLpa; }
    public void setAverageCtcLpa(Double averageCtcLpa) { this.averageCtcLpa = averageCtcLpa; }
}
