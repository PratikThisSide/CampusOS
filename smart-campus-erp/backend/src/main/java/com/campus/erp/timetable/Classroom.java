package com.campus.erp.timetable;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "classrooms")
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "room_number", nullable = false, unique = true, length = 30)
    private String roomNumber;

    @Column(name = "building", nullable = false, length = 50)
    private String building;

    @Column(name = "floor", nullable = false)
    private Integer floor = 1;

    @Column(name = "capacity", nullable = false)
    private Integer capacity = 60;

    @Enumerated(EnumType.STRING)
    @Column(name = "room_type", nullable = false, length = 30)
    private RoomType roomType = RoomType.LECTURE_HALL;

    @Column(name = "facilities", columnDefinition = "TEXT")
    private String facilities;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Classroom() {}

    public Classroom(String roomNumber, String building, Integer floor, Integer capacity, RoomType roomType, String facilities, Boolean isActive) {
        this.roomNumber = roomNumber;
        this.building = building;
        this.floor = floor != null ? floor : 1;
        this.capacity = capacity != null ? capacity : 60;
        this.roomType = roomType != null ? roomType : RoomType.LECTURE_HALL;
        this.facilities = facilities;
        this.isActive = isActive != null ? isActive : true;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String roomNumber;
        private String building;
        private Integer floor = 1;
        private Integer capacity = 60;
        private RoomType roomType = RoomType.LECTURE_HALL;
        private String facilities;
        private Boolean isActive = true;

        public Builder roomNumber(String roomNumber) { this.roomNumber = roomNumber; return this; }
        public Builder building(String building) { this.building = building; return this; }
        public Builder floor(Integer floor) { this.floor = floor; return this; }
        public Builder capacity(Integer capacity) { this.capacity = capacity; return this; }
        public Builder roomType(RoomType roomType) { this.roomType = roomType; return this; }
        public Builder facilities(String facilities) { this.facilities = facilities; return this; }
        public Builder isActive(Boolean isActive) { this.isActive = isActive; return this; }
        public Classroom build() {
            return new Classroom(roomNumber, building, floor, capacity, roomType, facilities, isActive);
        }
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

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
