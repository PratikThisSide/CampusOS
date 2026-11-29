package com.campus.erp.faculty;

import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.common.DuplicateResourceException;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.department.DepartmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class FacultyServiceImpl implements FacultyService {

    private final FacultyRepository facultyRepo;
    private final DepartmentRepository deptRepo;
    private final AuthorizationService authorizationService;

    public FacultyServiceImpl(FacultyRepository facultyRepo, DepartmentRepository deptRepo, AuthorizationService authorizationService) {
        this.facultyRepo = facultyRepo;
        this.deptRepo = deptRepo;
        this.authorizationService = authorizationService;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FacultyDTO> list(String search, UUID departmentId, String status, Pageable pageable) {
        authorizationService.checkFacultyListAccess();
        return facultyRepo.findAllFiltered(search, departmentId, status, pageable)
            .map(p -> new FacultyDTO(
                p.id(), p.employeeId(), p.firstName(), p.lastName(), p.getFullName(),
                p.email(), p.phone(), null, p.departmentName(),
                p.designation(), p.teachingHours(), p.coursesCount(), p.workload(),
                p.status(), null, null
            ));
    }

    @Override
    @Transactional(readOnly = true)
    public FacultyDTO getById(UUID id) {
        authorizationService.checkFacultyAccess(id);
        return facultyRepo.findById(id).map(FacultyDTO::from)
            .orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
    }

    @Override
    public FacultyDTO create(CreateFacultyRequest request) {
        authorizationService.checkCreateFaculty();
        if (facultyRepo.existsByEmployeeId(request.employeeId())) throw new DuplicateResourceException("Employee ID already exists");
        if (facultyRepo.existsByEmail(request.email())) throw new DuplicateResourceException("Email already exists");

        var dept = deptRepo.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        var f = new Faculty();
        f.setEmployeeId(request.employeeId());
        f.setFirstName(request.firstName());
        f.setLastName(request.lastName());
        f.setEmail(request.email());
        f.setPhone(request.phone());
        f.setDepartment(dept);
        f.setDesignation(request.designation());
        f.setTeachingHours(request.teachingHours() != null ? request.teachingHours() : 0);
        f.setWorkload(request.workload() != null ? request.workload() : 0);

        return FacultyDTO.from(facultyRepo.save(f));
    }

    @Override
    public FacultyDTO update(UUID id, UpdateFacultyRequest request) {
        authorizationService.checkFacultyAccess(id);
        authorizationService.checkUpdateFaculty();
        var f = facultyRepo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Faculty not found"));
        if (request.firstName() != null) f.setFirstName(request.firstName());
        if (request.lastName() != null) f.setLastName(request.lastName());
        if (request.email() != null) f.setEmail(request.email());
        if (request.phone() != null) f.setPhone(request.phone());
        if (request.designation() != null) f.setDesignation(request.designation());
        if (request.teachingHours() != null) f.setTeachingHours(request.teachingHours());
        if (request.workload() != null) f.setWorkload(request.workload());
        if (request.departmentId() != null) {
            var dept = deptRepo.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            f.setDepartment(dept);
        }
        if (request.status() != null) f.setStatus(Faculty.FacultyStatus.valueOf(request.status().toUpperCase()));
        return FacultyDTO.from(facultyRepo.save(f));
    }

    @Override
    public void delete(UUID id) {
        authorizationService.checkDeleteFaculty();
        if (!facultyRepo.existsById(id)) throw new ResourceNotFoundException("Faculty not found");
        facultyRepo.deleteById(id);
    }
}
