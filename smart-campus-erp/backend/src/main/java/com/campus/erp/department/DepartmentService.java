package com.campus.erp.department;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface DepartmentService {
    Page<DepartmentDTO> list(String search, Pageable pageable);
    DepartmentDTO getById(java.util.UUID id);
    DepartmentDTO create(CreateDepartmentRequest request);
    DepartmentDTO update(java.util.UUID id, UpdateDepartmentRequest request);
    void delete(java.util.UUID id);
}
