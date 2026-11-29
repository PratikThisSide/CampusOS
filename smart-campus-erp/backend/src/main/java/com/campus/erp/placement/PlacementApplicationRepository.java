package com.campus.erp.placement;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PlacementApplicationRepository extends JpaRepository<PlacementApplication, UUID> {
    Optional<PlacementApplication> findByDriveIdAndStudentId(UUID driveId, UUID studentId);
    List<PlacementApplication> findByStudentId(UUID studentId);
    Page<PlacementApplication> findByStudentId(UUID studentId, Pageable pageable);
    List<PlacementApplication> findByDriveId(UUID driveId);
    Page<PlacementApplication> findByDriveId(UUID driveId, Pageable pageable);
    Page<PlacementApplication> findByDriveIdAndCurrentStage(UUID driveId, ApplicationStage stage, Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM PlacementApplication a WHERE a.drive.id = :driveId")
    long countByDriveId(@Param("driveId") UUID driveId);

    @Query("SELECT COUNT(a) FROM PlacementApplication a WHERE a.currentStage = :stage")
    long countByCurrentStage(@Param("stage") ApplicationStage stage);

    boolean existsByDriveIdAndStudentId(UUID driveId, UUID studentId);
}
