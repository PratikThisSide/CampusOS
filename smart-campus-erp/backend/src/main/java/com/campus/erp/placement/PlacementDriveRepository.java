package com.campus.erp.placement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface PlacementDriveRepository extends JpaRepository<PlacementDrive, UUID> {
    Page<PlacementDrive> findByStatus(DriveStatus status, Pageable pageable);
    List<PlacementDrive> findByStatus(DriveStatus status);
    Page<PlacementDrive> findByCompanyId(UUID companyId, Pageable pageable);
    
    @Query("SELECT d FROM PlacementDrive d WHERE d.status IN ('UPCOMING', 'ONGOING') ORDER BY d.driveDate ASC")
    List<PlacementDrive> findActiveDrives();

    @Query("SELECT d FROM PlacementDrive d WHERE d.driveDate >= :startDate ORDER BY d.driveDate ASC")
    List<PlacementDrive> findUpcomingDrivesAfter(@Param("startDate") LocalDate startDate);

    long countByStatus(DriveStatus status);
}
