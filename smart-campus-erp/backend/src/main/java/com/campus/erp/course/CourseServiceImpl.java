package com.campus.erp.course;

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
public class CourseServiceImpl {

    private final CourseRepository repo;
    private final DepartmentRepository deptRepo;

    public CourseServiceImpl(CourseRepository repo, DepartmentRepository deptRepo) {
        this.repo = repo;
        this.deptRepo = deptRepo;
    }

    @Transactional(readOnly = true)
    public Page<CourseDTO> list(String search, UUID departmentId, Integer semester, Pageable pageable) {
        return repo.findAllFiltered(search, departmentId, semester, pageable).map(CourseDTO::from);
    }

    @Transactional(readOnly = true)
    public CourseDTO getById(UUID id) {
        return repo.findById(id).map(CourseDTO::from)
            .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    public CourseDTO create(CreateCourseRequest request) {
        if (repo.existsByCode(request.code())) throw new DuplicateResourceException("Course code already exists");
        var dept = deptRepo.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
        var course = new Course();
        course.setCode(request.code());
        course.setName(request.name());
        course.setDescription(request.description());
        course.setCredits(request.credits());
        course.setDepartment(dept);
        course.setSemesterOffered(request.semesterOffered());
        return CourseDTO.from(repo.save(course));
    }

    public void delete(UUID id) {
        if (!repo.existsById(id)) throw new ResourceNotFoundException("Course not found");
        repo.deleteById(id);
    }
}
