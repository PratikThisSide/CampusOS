package com.campus.erp.timetable;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.DayOfWeek;
import java.util.List;
import java.util.UUID;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, UUID> {
    List<TimeSlot> findByIsActiveTrueOrderBySlotOrderAsc();
    List<TimeSlot> findByDayOfWeekAndIsActiveTrueOrderBySlotOrderAsc(DayOfWeek dayOfWeek);
    List<TimeSlot> findByIsActiveTrueOrderByDayOfWeekAscSlotOrderAsc();
}
