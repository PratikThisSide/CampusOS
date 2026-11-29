package com.campus.erp.placement;

import com.campus.erp.department.Department;
import com.campus.erp.department.DepartmentRepository;
import com.campus.erp.student.Student;
import com.campus.erp.student.StudentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;
import java.util.List;
import java.util.UUID;

@Service
public class PlacementAnalyticsService {

    private final PlacementDriveRepository driveRepository;
    private final PlacementApplicationRepository applicationRepository;
    private final PlacementOfferRepository offerRepository;
    private final StudentSkillProfileRepository skillProfileRepository;
    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final CompanyRepository companyRepository;
    private final PlacementEligibilityService eligibilityService;
    private final PlacementReadinessService readinessService;

    public PlacementAnalyticsService(PlacementDriveRepository driveRepository,
                                     PlacementApplicationRepository applicationRepository,
                                     PlacementOfferRepository offerRepository,
                                     StudentSkillProfileRepository skillProfileRepository,
                                     StudentRepository studentRepository,
                                     DepartmentRepository departmentRepository,
                                     CompanyRepository companyRepository,
                                     PlacementEligibilityService eligibilityService,
                                     PlacementReadinessService readinessService) {
        this.driveRepository = driveRepository;
        this.applicationRepository = applicationRepository;
        this.offerRepository = offerRepository;
        this.skillProfileRepository = skillProfileRepository;
        this.studentRepository = studentRepository;
        this.departmentRepository = departmentRepository;
        this.companyRepository = companyRepository;
        this.eligibilityService = eligibilityService;
        this.readinessService = readinessService;
    }

    public PlacementDashboardDTO getDashboardAnalytics() {
        PlacementDashboardDTO dto = new PlacementDashboardDTO();

        long totalStudents = studentRepository.count();

        long placedCount = offerRepository.countDistinctPlacedStudents();
        dto.setTotalStudents(totalStudents);
        dto.setTotalPlacedStudents(placedCount);

        dto.setPlacementRatePercentage(totalStudents > 0
                ? Math.round((double) placedCount / totalStudents * 1000.0) / 10.0
                : null);

        BigDecimal avgCtc = offerRepository.findAverageAcceptedCtc();
        dto.setAverageCtcLpa(scale(avgCtc));

        BigDecimal maxCtc = offerRepository.findHighestAcceptedCtc();
        dto.setHighestCtcLpa(scale(maxCtc));

        List<PlacementOffer> offers = offerRepository.findByStatus(OfferStatus.ACCEPTED);
        List<BigDecimal> acceptedCtcs = offers.stream().map(PlacementOffer::getCtcLpa)
                .filter(value -> value != null).sorted().toList();
        dto.setMedianCtcLpa(median(acceptedCtcs));

        dto.setTotalDrivesConducted(driveRepository.count());
        dto.setUpcomingDrivesCount(driveRepository.countByStatus(DriveStatus.UPCOMING));
        dto.setTotalOffersReleased(offerRepository.count());

        BigDecimal avgReadiness = skillProfileRepository.findAverageCompositeReadiness();
        dto.setAverageReadinessScore(avgReadiness == null ? null : avgReadiness.doubleValue());

        // Aggregate only persisted accepted offers. Do not substitute illustrative values for missing records.
        Map<UUID, Object[]> departmentStats = new java.util.HashMap<>();
        for (Object[] row : offerRepository.findDepartmentPlacementStats()) {
            if (row[0] instanceof UUID departmentId) departmentStats.put(departmentId, row);
        }
        List<DepartmentPlacementDTO> deptList = new ArrayList<>();
        List<Department> departments = departmentRepository.findAll();
        for (Department d : departments) {
            long deptStudents = studentRepository.countByDepartmentId(d.getId());
            Object[] stats = departmentStats.get(d.getId());
            long deptPlaced = stats == null ? 0L : ((Number) stats[1]).longValue();
            BigDecimal dAvgCtc = stats == null || stats[2] == null ? null : scale((BigDecimal) stats[2]);
            Double dPct = deptStudents == 0 ? null
                    : Math.round((double) deptPlaced / deptStudents * 1000.0) / 10.0;
            deptList.add(new DepartmentPlacementDTO(d.getId(), d.getName(), d.getCode(), deptStudents,
                    deptPlaced, dPct, dAvgCtc));
        }
        dto.setDepartmentPlacements(deptList);

        // Tier counts are based on actual drives and accepted offers.
        Map<CompanyTier, Long> drivesByTier = new EnumMap<>(CompanyTier.class);
        driveRepository.findAll().forEach(drive -> {
            if (drive.getCompany() != null && drive.getCompany().getTier() != null) {
                drivesByTier.merge(drive.getCompany().getTier(), 1L, Long::sum);
            }
        });
        Map<CompanyTier, List<PlacementOffer>> offersByTier = new EnumMap<>(CompanyTier.class);
        offers.forEach(offer -> {
            if (offer.getCompany() != null && offer.getCompany().getTier() != null) {
                offersByTier.computeIfAbsent(offer.getCompany().getTier(), ignored -> new ArrayList<>()).add(offer);
            }
        });
        List<TierPlacementDTO> tierList = new ArrayList<>();
        for (CompanyTier tier : CompanyTier.values()) {
            List<PlacementOffer> tierOffers = offersByTier.getOrDefault(tier, List.of());
            BigDecimal tierAverage = tierOffers.stream().map(PlacementOffer::getCtcLpa)
                    .filter(value -> value != null).reduce(BigDecimal.ZERO, BigDecimal::add);
            long tierOfferCount = tierOffers.stream().filter(offer -> offer.getCtcLpa() != null).count();
            Double average = tierOfferCount == 0 ? null
                    : tierAverage.divide(BigDecimal.valueOf(tierOfferCount), 2, RoundingMode.HALF_UP).doubleValue();
            tierList.add(new TierPlacementDTO(tier, tier.name().replace('_', ' '),
                    drivesByTier.getOrDefault(tier, 0L), tierOffers.size(), average));
        }
        dto.setTierPlacements(tierList);

        // Skill scores remain unknown until profiles have real recorded values.
        List<SkillReadinessBreakdownDTO> breakdown = new ArrayList<>();
        BigDecimal avgDsa = skillProfileRepository.findAverageDsaScore();
        BigDecimal avgCore = skillProfileRepository.findAverageCoreCsScore();
        BigDecimal avgApt = skillProfileRepository.findAverageAptitudeScore();
        BigDecimal avgSoft = skillProfileRepository.findAverageSoftSkillsScore();
        BigDecimal avgMock = skillProfileRepository.findAverageMockInterviewScore();

        breakdown.add(new SkillReadinessBreakdownDTO("DSA & Problem Solving", value(avgDsa), null));
        breakdown.add(new SkillReadinessBreakdownDTO("Core CS & Systems", value(avgCore), null));
        breakdown.add(new SkillReadinessBreakdownDTO("Quantitative Aptitude", value(avgApt), null));
        breakdown.add(new SkillReadinessBreakdownDTO("Mock Interviews", value(avgMock), null));
        breakdown.add(new SkillReadinessBreakdownDTO("Soft Skills & Verbal", value(avgSoft), null));
        dto.setSkillBreakdown(breakdown);

        // No grounded placement insight generator is wired here yet.
        dto.setAiPlacementInsights(List.of());

        return dto;
    }

    private BigDecimal scale(BigDecimal value) {
        return value == null ? null : value.setScale(2, RoundingMode.HALF_UP);
    }

    private Double value(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private BigDecimal median(List<BigDecimal> sortedValues) {
        if (sortedValues.isEmpty()) return null;
        int middle = sortedValues.size() / 2;
        if (sortedValues.size() % 2 == 1) return scale(sortedValues.get(middle));
        return sortedValues.get(middle - 1).add(sortedValues.get(middle))
                .divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
    }

    public StudentPlacementSummaryDTO getStudentSummary(UUID studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found: " + studentId));

        StudentPlacementSummaryDTO dto = new StudentPlacementSummaryDTO();
        dto.setStudentId(student.getId());
        dto.setStudentName(student.getFullName());
        dto.setEnrollmentNo(student.getEnrollmentNo());
        dto.setDepartmentName(student.getDepartment() != null ? student.getDepartment().getName() : "Engineering");

        StudentSkillProfile profile = readinessService.getOrCreateProfile(student.getId());
        dto.setSkillProfile(new StudentSkillProfileDTO(profile));

        List<PlacementOffer> offers = offerRepository.findByStudentId(student.getId());
        dto.setActiveOffers(offers.stream().map(PlacementOfferDTO::new).toList());

        boolean isPlaced = offers.stream().anyMatch(o -> o.getStatus() == OfferStatus.ACCEPTED);
        dto.setPlaced(isPlaced);

        BigDecimal maxOffer = offers.stream()
                .map(PlacementOffer::getCtcLpa)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);
        dto.setHighestOfferedCtc(maxOffer);

        List<PlacementApplication> applications = applicationRepository.findByStudentId(student.getId());
        dto.setActiveApplications(applications.stream().map(PlacementApplicationDTO::new).toList());

        List<PlacementDrive> activeDrives = driveRepository.findActiveDrives();
        List<PlacementDriveDTO> eligibleDrives = new ArrayList<>();
        for (PlacementDrive d : activeDrives) {
            PlacementEligibilityDTO verdict = eligibilityService.checkEligibility(student, d);
            if (verdict.isEligible()) {
                PlacementDriveDTO dDto = new PlacementDriveDTO(d);
                dDto.setTotalApplicants(applicationRepository.countByDriveId(d.getId()));
                eligibleDrives.add(dDto);
            }
        }
        dto.setEligibleDrives(eligibleDrives);

        dto.setAiCareerRecommendations(readinessService.generateCareerRecommendations(profile));

        return dto;
    }
}
