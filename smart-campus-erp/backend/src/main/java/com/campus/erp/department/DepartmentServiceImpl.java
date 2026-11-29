package com.campus.erp.department;

import com.campus.erp.common.DuplicateResourceException;
import com.campus.erp.common.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentRepository repo;

    public DepartmentServiceImpl(DepartmentRepository repo) { this.repo = repo; }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartmentDTO> list(String search, Pageable pageable) {
        if (search != null && !search.isBlank()) {
            return repo.search(search, pageable).map(DepartmentDTO::from);
        }
        return repo.findAll(pageable).map(DepartmentDTO::from);
    }

    @Override
    @Transactional(readOnly = true)
    public DepartmentDTO getById(UUID id) {
        var dept = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        return DepartmentDTO.from(dept);
    }

    @Override
    public DepartmentDTO create(CreateDepartmentRequest request) {
        if (repo.existsByCode(request.code())) throw new DuplicateResourceException("Department code already exists");
        var dept = new Department(request.code(), request.name(), request.description());
        return DepartmentDTO.from(repo.save(dept));
    }

    @Override
    public DepartmentDTO update(UUID id, UpdateDepartmentRequest request) {
        var dept = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        if (request.name() != null) dept.setName(request.name());
        if (request.description() != null) dept.setDescription(request.description());
        return DepartmentDTO.from(repo.save(dept));
    }

    @Override
    public void delete(UUID id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Department not found");
        repo.deleteById(id);
    }
}
