package com.campus.erp.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClassroomRepository extends JpaRepository<Classroom, UUID> {
    Optional<Classroom> findByRoomNumber(String roomNumber);
    List<Classroom> findByIsActiveTrueOrderByRoomNumberAsc();
    List<Classroom> findByBuildingAndIsActiveTrueOrderByRoomNumberAsc(String building);
    List<Classroom> findByCapacityGreaterThanEqualAndIsActiveTrueOrderByCapacityAsc(int minCapacity);
    List<Classroom> findByRoomTypeAndIsActiveTrueOrderByRoomNumberAsc(RoomType roomType);
}
