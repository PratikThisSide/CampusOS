package com.campus.erp.faculty;

import com.campus.erp.department.Department;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "faculty", indexes = {
    @Index(name = "idx_faculty_employee_id", columnList = "employee_id", unique = true),
    @Index(name = "idx_faculty_department", columnList = "department_id"),
    @Index(name = "idx_faculty_email", columnList = "email", unique = true)
})
public class Faculty {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @NotBlank(message = "Employee ID is required")
    @Column(name = "employee_id", nullable = false, unique = true, length = 20)
    private String employeeId;

    @NotBlank(message = "First name is required")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 15)
    private String phone;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @Column(length = 50)
    private String designation;

    @Column(nullable = false)
    @Min(0)
    private Integer teachingHours = 0;

    @Column(nullable = false)
    @Min(0)
    private Integer coursesCount = 0;

    @Column(nullable = false)
    @Min(0)
    @Max(150)
    private Integer workload = 0;

    @Column(nullable = false, length = 20)
    @Enumerated(EnumType.STRING)
    private FacultyStatus status = FacultyStatus.AVAILABLE;

    @CreationTimestamp
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;

    public enum FacultyStatus { AVAILABLE, IN_CLASS, ON_LEAVE }

    public Faculty() {}

    public UUID getId() { return id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }
    public Integer getTeachingHours() { return teachingHours; }
    public void setTeachingHours(Integer teachingHours) { this.teachingHours = teachingHours; }
    public Integer getCoursesCount() { return coursesCount; }
    public void setCoursesCount(Integer coursesCount) { this.coursesCount = coursesCount; }
    public Integer getWorkload() { return workload; }
    public void setWorkload(Integer workload) { this.workload = workload; }
    public FacultyStatus getStatus() { return status; }
    public void setStatus(FacultyStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public String getFullName() { return firstName + " " + lastName; }
}
