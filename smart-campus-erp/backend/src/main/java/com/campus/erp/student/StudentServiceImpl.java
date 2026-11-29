package com.campus.erp.student;

import com.campus.erp.auth.AcademicScopeService;
import com.campus.erp.auth.AuthorizationService;
import com.campus.erp.auth.User;
import com.campus.erp.auth.UserRepository;
import com.campus.erp.common.DuplicateResourceException;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.department.DepartmentRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepo;
    private final DepartmentRepository deptRepo;
    private final AuthorizationService authorizationService;
    private final AcademicScopeService academicScopeService;
    private final UserRepository userRepo;

    public StudentServiceImpl(
            StudentRepository studentRepo,
            DepartmentRepository deptRepo,
            AuthorizationService authorizationService,
            AcademicScopeService academicScopeService,
            UserRepository userRepo
    ) {
        this.studentRepo = studentRepo;
        this.deptRepo = deptRepo;
        this.authorizationService = authorizationService;
        this.academicScopeService = academicScopeService;
        this.userRepo = userRepo;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<StudentDTO> list(String search, UUID departmentId, Integer semester, String section, String status, Pageable pageable) {
        authorizationService.checkListAccess();
        Set<UUID> accessibleIds = academicScopeService.getAccessibleStudentIds();
        boolean enforceScope = (accessibleIds != null);
        Collection<UUID> idsToFilter = enforceScope ? (accessibleIds.isEmpty() ? List.of(UUID.randomUUID()) : accessibleIds) : List.of(UUID.randomUUID());

        return studentRepo.findAllFiltered(enforceScope, idsToFilter, search, departmentId, semester, section, status, pageable)
            .map(p -> new StudentDTO(
                p.id(), p.enrollmentNo(), p.firstName(), p.lastName(), p.getFullName(),
                p.email(), null, null, p.departmentName(), p.departmentCode(),
                p.semester(), p.section(), null, p.cumulativeGpa(),
                p.attendancePercentage(), p.status(), null, null
            ));
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getById(UUID id) {
        StudentDetailProjection p = studentRepo.findDetailById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
        academicScopeService.checkStudentAccess(id);
        return new StudentDTO(
            p.id(), p.enrollmentNo(), p.firstName(), p.lastName(), p.getFullName(),
            p.email(), p.phone(), p.departmentId(), p.departmentName(), p.departmentCode(),
            p.semester(), p.section(), p.currentSemesterGpa(), p.cumulativeGpa(),
            p.attendancePercentage(), p.status(), p.createdAt(), p.updatedAt()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StudentDTO getMyProfile() {
        UUID userId = authorizationService.getCurrentUserId();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to this account");
        }
        return getById(user.getStudentId());
    }

    @Override
    public StudentDTO create(CreateStudentRequest request) {
        authorizationService.checkCreateStudent();
        if (studentRepo.existsByEnrollmentNo(request.enrollmentNo()))
            throw new DuplicateResourceException("Enrollment number already exists");
        if (studentRepo.existsByEmail(request.email()))
            throw new DuplicateResourceException("Email already exists");

        var dept = deptRepo.findById(request.departmentId())
            .orElseThrow(() -> new ResourceNotFoundException("Department not found"));

        var student = new Student();
        student.setEnrollmentNo(request.enrollmentNo());
        student.setFirstName(request.firstName());
        student.setLastName(request.lastName());
        student.setEmail(request.email());
        student.setPhone(request.phone());
        student.setDateOfBirth(request.dateOfBirth());
        student.setGender(request.gender());
        student.setDepartment(dept);
        student.setSemester(request.semester());
        student.setSection(request.section());

        return StudentDTO.from(studentRepo.save(student));
    }

    @Override
    public StudentDTO update(UUID id, UpdateStudentRequest request) {
        authorizationService.checkUpdateStudent();
        var student = studentRepo.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (request.firstName() != null) student.setFirstName(request.firstName());
        if (request.lastName() != null) student.setLastName(request.lastName());
        if (request.email() != null) student.setEmail(request.email());
        if (request.phone() != null) student.setPhone(request.phone());
        if (request.dateOfBirth() != null) student.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) student.setGender(request.gender());
        if (request.semester() != null) student.setSemester(request.semester());
        if (request.section() != null) student.setSection(request.section());
        if (request.attendancePercentage() != null) student.setAttendancePercentage(request.attendancePercentage());
        if (request.departmentId() != null) {
            var dept = deptRepo.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            student.setDepartment(dept);
        }

        return StudentDTO.from(studentRepo.save(student));
    }

    @Override
    public StudentDTO updateMyProfile(StudentSelfUpdateRequest request) {
        UUID userId = authorizationService.getCurrentUserId();
        User user = userRepo.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getStudentId() == null) {
            throw new ResourceNotFoundException("No student profile linked to account");
        }

        Student student = studentRepo.findById(user.getStudentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student record not found"));

        // Only explicitly whitelisted personal fields can be edited by students
        if (request.phone() != null) student.setPhone(request.phone());
        if (request.dateOfBirth() != null) student.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) student.setGender(request.gender());

        return StudentDTO.from(studentRepo.save(student));
    }

    @Override
    public void delete(UUID id) {
        authorizationService.checkDeleteStudent();
        if (!studentRepo.existsById(id))
            throw new ResourceNotFoundException("Student not found");
        studentRepo.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentSummaryDTO getSummary() {
        authorizationService.checkListAccess();
        Set<UUID> accessibleIds = academicScopeService.getAccessibleStudentIds();
        if (accessibleIds != null) {
            if (accessibleIds.isEmpty()) return new StudentSummaryDTO(0, 0.0, 0);
            long total = studentRepo.countByIds(accessibleIds);
            Double avgAtt = studentRepo.averageAttendanceByIds(accessibleIds);
            long atRisk = studentRepo.countByAttendanceBelowAndIds(75.0, accessibleIds);
            return new StudentSummaryDTO(total, avgAtt != null ? avgAtt : 0.0, atRisk);
        }

        Double avgAtt = studentRepo.averageAttendance();
        return new StudentSummaryDTO(
                studentRepo.count(),
                avgAtt != null ? avgAtt : 0.0,
                studentRepo.countByAttendanceBelow(75.0));
    }

    @Override
    @Transactional(readOnly = true)
    public List<DepartmentHierarchyDTO> getHierarchy() {
        authorizationService.checkListAccess();
        Set<UUID> accessibleIds = academicScopeService.getAccessibleStudentIds();
        List<Student> allStudents = studentRepo.findAllWithDepartment();

        Map<UUID, DepartmentHierarchyDTO> deptMap = new LinkedHashMap<>();

        for (Student s : allStudents) {
            if (accessibleIds != null && !accessibleIds.contains(s.getId())) {
                continue; // Scope check
            }
            if (s.getDepartment() == null) continue;

            UUID deptId = s.getDepartment().getId();
            DepartmentHierarchyDTO deptDto = deptMap.computeIfAbsent(deptId, k -> 
                new DepartmentHierarchyDTO(deptId, s.getDepartment().getName(), s.getDepartment().getCode())
            );
            deptDto.setTotalStudents(deptDto.getTotalStudents() + 1);

            int semNum = s.getSemester() != null ? s.getSemester() : 1;
            DepartmentHierarchyDTO.SemesterHierarchyDTO semDto = deptDto.getSemesters().stream()
                .filter(sem -> sem.getSemester() == semNum)
                .findFirst()
                .orElseGet(() -> {
                    var newSem = new DepartmentHierarchyDTO.SemesterHierarchyDTO(semNum);
                    deptDto.getSemesters().add(newSem);
                    return newSem;
                });
            semDto.setTotalStudents(semDto.getTotalStudents() + 1);

            String secName = s.getSection() != null ? s.getSection() : "A";
            DepartmentHierarchyDTO.SectionHierarchyDTO secDto = semDto.getSections().stream()
                .filter(sec -> sec.getSection().equalsIgnoreCase(secName))
                .findFirst()
                .orElseGet(() -> {
                    var newSec = new DepartmentHierarchyDTO.SectionHierarchyDTO(secName);
                    semDto.getSections().add(newSec);
                    return newSec;
                });
            secDto.setTotalStudents(secDto.getTotalStudents() + 1);
            secDto.getStudents().add(StudentDTO.from(s));
        }

        return new ArrayList<>(deptMap.values());
    }
}
