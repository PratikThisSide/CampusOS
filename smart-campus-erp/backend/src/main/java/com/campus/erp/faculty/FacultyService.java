package com.campus.erp.faculty;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.UUID;

public interface FacultyService {
    Page<FacultyDTO> list(String search, UUID departmentId, String status, Pageable pageable);
    FacultyDTO getById(UUID id);
    FacultyDTO create(CreateFacultyRequest request);
    FacultyDTO update(UUID id, UpdateFacultyRequest request);
    void delete(UUID id);
}
