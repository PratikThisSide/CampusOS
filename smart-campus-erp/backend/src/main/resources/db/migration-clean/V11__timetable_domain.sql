-- Clean production install derived from db/migration/V11__timetable_domain.sql; data mutations omitted.
-- V11__timetable_domain.sql
-- Smart Timetable, Classrooms, Time Slots, Schedules, and Conflict Management

-- 1. Classrooms & Lecture Halls
CREATE TABLE IF NOT EXISTS classrooms (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    room_number VARCHAR(30) NOT NULL UNIQUE,
    building VARCHAR(50) NOT NULL,
    floor INT NOT NULL DEFAULT 1,
    capacity INT NOT NULL DEFAULT 60,
    room_type VARCHAR(30) NOT NULL DEFAULT 'LECTURE_HALL', -- 'LECTURE_HALL', 'LAB', 'SEMINAR_ROOM', 'AUDITORIUM'
    facilities TEXT,                                       -- 'Projector, Smart Board, AC, Audio System'
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_classrooms_building ON classrooms(building);
CREATE INDEX IF NOT EXISTS idx_classrooms_room_type ON classrooms(room_type);
CREATE INDEX IF NOT EXISTS idx_classrooms_capacity ON classrooms(capacity);

-- 2. Master Academic Time Slots
CREATE TABLE IF NOT EXISTS time_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    day_of_week VARCHAR(15) NOT NULL,                      -- 'MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY', 'SATURDAY', 'SUNDAY'
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    slot_label VARCHAR(50) NOT NULL,                       -- '09:00 - 10:00'
    slot_order INT NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_day_times UNIQUE (day_of_week, start_time, end_time)
);

CREATE INDEX IF NOT EXISTS idx_time_slots_day ON time_slots(day_of_week);
CREATE INDEX IF NOT EXISTS idx_time_slots_order ON time_slots(slot_order);

-- 3. Scheduled Timetable Entries
CREATE TABLE IF NOT EXISTS timetable_entries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    section_id UUID NOT NULL REFERENCES sections(id) ON DELETE CASCADE,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    faculty_id UUID NOT NULL REFERENCES faculty(id) ON DELETE RESTRICT,
    classroom_id UUID NOT NULL REFERENCES classrooms(id) ON DELETE RESTRICT,
    time_slot_id UUID NOT NULL REFERENCES time_slots(id) ON DELETE RESTRICT,
    recurrence_type VARCHAR(20) NOT NULL DEFAULT 'WEEKLY', -- 'WEEKLY', 'BIWEEKLY'
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',          -- 'ACTIVE', 'CANCELLED', 'RESCHEDULED'
    notes VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tt_entries_term ON timetable_entries(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_tt_entries_section ON timetable_entries(section_id);
CREATE INDEX IF NOT EXISTS idx_tt_entries_faculty ON timetable_entries(faculty_id);
CREATE INDEX IF NOT EXISTS idx_tt_entries_room ON timetable_entries(classroom_id);
CREATE INDEX IF NOT EXISTS idx_tt_entries_slot ON timetable_entries(time_slot_id);
CREATE INDEX IF NOT EXISTS idx_tt_entries_status ON timetable_entries(status);

-- 4. Timetable Conflict Tracking Table
CREATE TABLE IF NOT EXISTS timetable_conflicts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    academic_term_id UUID NOT NULL REFERENCES academic_terms(id) ON DELETE CASCADE,
    entry1_id UUID NOT NULL REFERENCES timetable_entries(id) ON DELETE CASCADE,
    entry2_id UUID REFERENCES timetable_entries(id) ON DELETE CASCADE,
    conflict_type VARCHAR(30) NOT NULL,                    -- 'FACULTY_CLASH', 'ROOM_CLASH', 'SECTION_CLASH', 'CAPACITY_OVERFLOW'
    severity VARCHAR(20) NOT NULL DEFAULT 'HIGH',          -- 'HIGH', 'MEDIUM', 'LOW'
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DETECTED',        -- 'DETECTED', 'RESOLVED', 'IGNORED'
    resolution_details TEXT,
    detected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_tt_conflicts_term ON timetable_conflicts(academic_term_id);
CREATE INDEX IF NOT EXISTS idx_tt_conflicts_status ON timetable_conflicts(status);
CREATE INDEX IF NOT EXISTS idx_tt_conflicts_type ON timetable_conflicts(conflict_type);
