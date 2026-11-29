package com.campus.erp.finance;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class FeeStructureDTO {

    private UUID id;
    private String name;
    private UUID academicTermId;
    private String termName;
    private UUID departmentId;
    private String departmentName;
    private FeeType feeType;
    private BigDecimal amount;
    private LocalDate dueDate;
    private String description;
    private Boolean active;
    private Instant createdAt;

    public FeeStructureDTO() {}

    public FeeStructureDTO(UUID id, String name, UUID academicTermId, String termName, UUID departmentId, String departmentName, FeeType feeType, BigDecimal amount, LocalDate dueDate, String description, Boolean active, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.academicTermId = academicTermId;
        this.termName = termName;
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.feeType = feeType;
        this.amount = amount;
        this.dueDate = dueDate;
        this.description = description;
        this.active = active;
        this.createdAt = createdAt;
    }

    public static FeeStructureDTO fromEntity(FeeStructure fs) {
        if (fs == null) return null;
        return new FeeStructureDTO(
            fs.getId(),
            fs.getName(),
            fs.getAcademicTerm() != null ? fs.getAcademicTerm().getId() : null,
            fs.getAcademicTerm() != null ? fs.getAcademicTerm().getTermName() : null,
            fs.getDepartment() != null ? fs.getDepartment().getId() : null,
            fs.getDepartment() != null ? fs.getDepartment().getName() : null,
            fs.getFeeType(),
            fs.getAmount(),
            fs.getDueDate(),
            fs.getDescription(),
            fs.getActive(),
            fs.getCreatedAt()
        );
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public UUID getAcademicTermId() { return academicTermId; }
    public void setAcademicTermId(UUID academicTermId) { this.academicTermId = academicTermId; }
    public String getTermName() { return termName; }
    public void setTermName(String termName) { this.termName = termName; }
    public UUID getDepartmentId() { return departmentId; }
    public void setDepartmentId(UUID departmentId) { this.departmentId = departmentId; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public FeeType getFeeType() { return feeType; }
    public void setFeeType(FeeType feeType) { this.feeType = feeType; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
