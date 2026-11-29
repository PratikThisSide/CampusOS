package com.campus.erp.timetable;

import java.util.UUID;

public class ClassroomDTO {
    private UUID id;
    private String roomNumber;
    private String building;
    private Integer floor;
    private Integer capacity;
    private RoomType roomType;
    private String facilities;
    private Boolean isActive;

    public ClassroomDTO() {}

    public ClassroomDTO(UUID id, String roomNumber, String building, Integer floor, Integer capacity, RoomType roomType, String facilities, Boolean isActive) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.building = building;
        this.floor = floor;
        this.capacity = capacity;
        this.roomType = roomType;
        this.facilities = facilities;
        this.isActive = isActive;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private UUID id;
        private String roomNumber;
        private String building;
        private Integer floor;
        private Integer capacity;
        private RoomType roomType;
        private String facilities;
        private Boolean isActive;

        public Builder id(UUID id) { this.id = id; return this; }
        public Builder roomNumber(String roomNumber) { this.roomNumber = roomNumber; return this; }
        public Builder building(String building) { this.building = building; return this; }
        public Builder floor(Integer floor) { this.floor = floor; return this; }
        public Builder capacity(Integer capacity) { this.capacity = capacity; return this; }
        public Builder roomType(RoomType roomType) { this.roomType = roomType; return this; }
        public Builder facilities(String facilities) { this.facilities = facilities; return this; }
        public Builder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public ClassroomDTO build() {
            return new ClassroomDTO(id, roomNumber, building, floor, capacity, roomType, facilities, isActive);
        }
    }

    public static ClassroomDTO fromEntity(Classroom c) {
        if (c == null) return null;
        return builder()
                .id(c.getId())
                .roomNumber(c.getRoomNumber())
                .building(c.getBuilding())
                .floor(c.getFloor())
                .capacity(c.getCapacity())
                .roomType(c.getRoomType())
                .facilities(c.getFacilities())
                .isActive(c.getIsActive())
                .build();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }

    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }

    public Integer getFloor() { return floor; }
    public void setFloor(Integer floor) { this.floor = floor; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType roomType) { this.roomType = roomType; }

    public String getFacilities() { return facilities; }
    public void setFacilities(String facilities) { this.facilities = facilities; }

    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
}
