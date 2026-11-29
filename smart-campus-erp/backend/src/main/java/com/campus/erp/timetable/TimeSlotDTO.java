package com.campus.erp.timetable;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

public class TimeSlotDTO {
    private UUID id;
    private DayOfWeek dayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private String slotLabel;
    private Integer slotOrder;
    private Boolean isActive;

    public TimeSlotDTO() {}

    public TimeSlotDTO(UUID id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, String slotLabel, Integer slotOrder, Boolean isActive) {
        this.id = id;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.slotLabel = slotLabel;
        this.slotOrder = slotOrder;
        this.isActive = isActive;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private DayOfWeek dayOfWeek;
        private LocalTime startTime;
        private LocalTime endTime;
        private String slotLabel;
        private Integer slotOrder;
        private Boolean isActive;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder dayOfWeek(DayOfWeek dayOfWeek) { this.dayOfWeek = dayOfWeek; return this; }
        public Builder startTime(LocalTime startTime) { this.startTime = startTime; return this; }
        public Builder endTime(LocalTime endTime) { this.endTime = endTime; return this; }
        public Builder slotLabel(String slotLabel) { this.slotLabel = slotLabel; return this; }
        public Builder slotOrder(Integer slotOrder) { this.slotOrder = slotOrder; return this; }
        public Builder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public TimeSlotDTO build() {
            return new TimeSlotDTO(id, dayOfWeek, startTime, endTime, slotLabel, slotOrder, isActive);
        }
    }

    public static TimeSlotDTO fromEntity(TimeSlot ts) {
        if (ts == null) return null;
        return builder()
                .id(ts.getId())
                .dayOfWeek(ts.getDayOfWeek())
                .startTime(ts.getStartTime())
                .endTime(ts.getEndTime())
                .slotLabel(ts.getSlotLabel())
                .slotOrder(ts.getSlotOrder())
                .isActive(ts.getIsActive())
                .build();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public void setDayOfWeek(DayOfWeek dayOfWeek) { this.dayOfWeek = dayOfWeek; }

    public LocalTime getStartTime() { return startTime; }
    public void setStartTime(LocalTime startTime) { this.startTime = startTime; }

    public LocalTime getEndTime() { return endTime; }
    public void setEndTime(LocalTime endTime) { this.endTime = endTime; }

    public String getSlotLabel() { return slotLabel; }
    public void setSlotLabel(String slotLabel) { this.slotLabel = slotLabel; }

    public Integer getSlotOrder() { return slotOrder; }
    public void setSlotOrder(Integer slotOrder) { this.slotOrder = slotOrder; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
