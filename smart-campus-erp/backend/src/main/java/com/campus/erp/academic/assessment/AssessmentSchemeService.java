package com.campus.erp.academic.assessment;

import com.campus.erp.academic.AcademicTerm;
import com.campus.erp.academic.AcademicTermRepository;
import com.campus.erp.common.ResourceNotFoundException;
import com.campus.erp.common.ValidationException;
import com.campus.erp.course.Course;
import com.campus.erp.course.CourseRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AssessmentSchemeService {

    private static final Logger log = LoggerFactory.getLogger(AssessmentSchemeService.class);

    private final AssessmentSchemeRepository schemeRepo;
    private final AssessmentComponentRepository componentRepo;
    private final CourseRepository courseRepo;
    private final AcademicTermRepository termRepo;

    public AssessmentSchemeService(
            AssessmentSchemeRepository schemeRepo,
            AssessmentComponentRepository componentRepo,
            CourseRepository courseRepo,
            AcademicTermRepository termRepo
    ) {
        this.schemeRepo = schemeRepo;
        this.componentRepo = componentRepo;
        this.courseRepo = courseRepo;
        this.termRepo = termRepo;
    }

    @Transactional(readOnly = true)
    public List<AssessmentSchemeDTO> getSchemesForCourse(UUID courseId) {
        return schemeRepo.findByCourseId(courseId).stream()
                .map(AssessmentSchemeDTO::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssessmentSchemeDTO getSchemeById(UUID id) {
        AssessmentScheme scheme = schemeRepo.findByIdWithComponents(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment scheme not found: " + id));
        return AssessmentSchemeDTO.fromEntity(scheme);
    }

    public AssessmentSchemeDTO createScheme(AssessmentSchemeDTO dto) {
        if (dto.name() == null || dto.name().isBlank()) {
            throw new ValidationException("Scheme name is required");
        }

        Course course = null;
        if (dto.courseId() != null) {
            course = courseRepo.findById(dto.courseId())
                    .orElseThrow(() -> new ResourceNotFoundException("Course not found: " + dto.courseId()));
        }

        AcademicTerm term = null;
        if (dto.academicTermId() != null) {
            term = termRepo.findById(dto.academicTermId())
                    .orElseThrow(() -> new ResourceNotFoundException("Academic term not found: " + dto.academicTermId()));
        }

        AssessmentScheme scheme = new AssessmentScheme(
                dto.name(),
                course,
                term,
                dto.programId(),
                dto.totalWeight() != null ? dto.totalWeight() : 100.0
        );

        if (dto.components() != null && !dto.components().isEmpty()) {
            java.util.Set<String> seenNames = new java.util.HashSet<>();
            java.math.BigDecimal sumWeights = java.math.BigDecimal.ZERO;
            for (AssessmentComponentDTO cDto : dto.components()) {
                if (cDto.name() == null || cDto.name().isBlank()) {
                    throw new ValidationException("Component name is required");
                }
                String normName = cDto.name().trim().toLowerCase();
                if (!seenNames.add(normName)) {
                    throw new ValidationException("Duplicate component name in scheme: " + cDto.name());
                }
                if (cDto.weightage() == null || cDto.weightage() <= 0.0 || cDto.weightage() > 100.0) {
                    throw new ValidationException("Component weightage must be strictly greater than 0 and <= 100: " + cDto.name());
                }
                if (cDto.maxMarks() == null || cDto.maxMarks() <= 0) {
                    throw new ValidationException("Component max marks must be greater than 0: " + cDto.name());
                }
                sumWeights = sumWeights.add(java.math.BigDecimal.valueOf(cDto.weightage()));

                AssessmentComponent comp = new AssessmentComponent(
                        scheme,
                        cDto.name().trim(),
                        cDto.componentType(),
                        cDto.weightage(),
                        cDto.maxMarks(),
                        cDto.passingMarks(),
                        cDto.displayOrder()
                );
                scheme.addComponent(comp);
            }

            if (sumWeights.setScale(2, java.math.RoundingMode.HALF_UP).compareTo(new java.math.BigDecimal("100.00")) != 0) {
                throw new ValidationException("Total component weights must sum to exactly 100%. Current sum: " + sumWeights + "%");
            }
        }

        // Deactivate previous active schemes for this course and term to uphold single-active invariant
        if (course != null && term != null) {
            List<AssessmentScheme> existingActive = schemeRepo.findActiveSchemesByCourseAndTerm(course.getId(), term.getId());
            for (AssessmentScheme oldScheme : existingActive) {
                oldScheme.setStatus(AssessmentScheme.SchemeStatus.INACTIVE);
                schemeRepo.save(oldScheme);
            }
            schemeRepo.flush();
        }

        AssessmentScheme saved = schemeRepo.save(scheme);
        log.info("Created assessment scheme {} for course {}", saved.getId(), dto.courseId());
        return AssessmentSchemeDTO.fromEntity(saved);
    }

    public AssessmentSchemeDTO addComponent(UUID schemeId, AssessmentComponentDTO cDto) {
        AssessmentScheme scheme = schemeRepo.findByIdWithComponents(schemeId)
                .orElseThrow(() -> new ResourceNotFoundException("Assessment scheme not found: " + schemeId));

        if (cDto.name() == null || cDto.name().isBlank()) {
            throw new ValidationException("Component name is required");
        }
        if (cDto.weightage() == null || cDto.weightage() <= 0.0 || cDto.weightage() > 100.0) {
            throw new ValidationException("Component weightage must be strictly greater than 0 and <= 100");
        }
        if (cDto.maxMarks() == null || cDto.maxMarks() <= 0) {
            throw new ValidationException("Component max marks must be greater than 0");
        }

        // Check duplicate name
        boolean nameExists = scheme.getComponents().stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(cDto.name().trim()));
        if (nameExists) {
            throw new ValidationException("Component with name '" + cDto.name() + "' already exists in this scheme");
        }

        java.math.BigDecimal currentSum = scheme.getComponents().stream()
                .map(c -> java.math.BigDecimal.valueOf(c.getWeightage()))
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
        java.math.BigDecimal targetSum = currentSum.add(java.math.BigDecimal.valueOf(cDto.weightage()));
        if (targetSum.compareTo(new java.math.BigDecimal("100.001")) > 0) {
            throw new ValidationException("Adding component exceeds total weight of 100%. Remaining capacity: " + (100.0 - currentSum.doubleValue()) + "%");
        }

        AssessmentComponent comp = new AssessmentComponent(
                scheme,
                cDto.name().trim(),
                cDto.componentType(),
                cDto.weightage(),
                cDto.maxMarks(),
                cDto.passingMarks(),
                cDto.displayOrder() != null ? cDto.displayOrder() : scheme.getComponents().size() + 1
        );
        scheme.addComponent(comp);
        AssessmentScheme saved = schemeRepo.save(scheme);
        return AssessmentSchemeDTO.fromEntity(saved);
    }
}
