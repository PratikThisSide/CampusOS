package com.campus.erp.student;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface StudentService {
    Page<StudentDTO> list(String search, UUID departmentId, Integer semester, String section, String status, Pageable pageable);
    StudentDTO getById(UUID id);
    StudentDTO getMyProfile();
    StudentDTO create(CreateStudentRequest request);
    StudentDTO update(UUID id, UpdateStudentRequest request);
    StudentDTO updateMyProfile(StudentSelfUpdateRequest request);
    void delete(UUID id);
    StudentSummaryDTO getSummary();
    List<DepartmentHierarchyDTO> getHierarchy();
}
