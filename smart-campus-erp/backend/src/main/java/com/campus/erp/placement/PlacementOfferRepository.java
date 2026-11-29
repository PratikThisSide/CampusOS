package com.campus.erp.placement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlacementOfferRepository extends JpaRepository<PlacementOffer, UUID> {
    List<PlacementOffer> findByStudentId(UUID studentId);
    Page<PlacementOffer> findByStudentId(UUID studentId, Pageable pageable);
    List<PlacementOffer> findByCompanyId(UUID companyId);
    List<PlacementOffer> findByDriveId(UUID driveId);
    List<PlacementOffer> findByStatus(OfferStatus status);
    Optional<PlacementOffer> findByApplicationId(UUID applicationId);

    @Query("SELECT COUNT(DISTINCT o.student.id) FROM PlacementOffer o WHERE o.status = 'ACCEPTED'")
    long countDistinctPlacedStudents();

    @Query("SELECT MAX(o.ctcLpa) FROM PlacementOffer o WHERE o.status = 'ACCEPTED'")
    BigDecimal findHighestAcceptedCtc();

    @Query("SELECT AVG(o.ctcLpa) FROM PlacementOffer o WHERE o.status = 'ACCEPTED'")
    BigDecimal findAverageAcceptedCtc();

    @Query("SELECT o.student.department.id, COUNT(DISTINCT o.student.id), AVG(o.ctcLpa) " +
           "FROM PlacementOffer o WHERE o.status = 'ACCEPTED' GROUP BY o.student.department.id")
    List<Object[]> findDepartmentPlacementStats();
}
