package com.campus.erp.placement;

public class SkillReadinessBreakdownDTO {
    private String skill;
    private Double score;
    private String benchmark; // e.g. "Industry Standard: 75%"

    public SkillReadinessBreakdownDTO() {}

    public SkillReadinessBreakdownDTO(String skill, Double score, String benchmark) {
        this.skill = skill;
        this.score = score;
        this.benchmark = benchmark;
    }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public Double getScore() { return score; }
    public void setScore(Double score) { this.score = score; }

    public String getBenchmark() { return benchmark; }
    public void setBenchmark(String benchmark) { this.benchmark = benchmark; }
}
