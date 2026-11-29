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

-- Seed Classrooms
INSERT INTO classrooms (room_number, building, floor, capacity, room_type, facilities) VALUES
('LH-101', 'Block A (Main)', 1, 80, 'LECTURE_HALL', 'Projector, Smart Board, Sound System, AC'),
('LH-102', 'Block A (Main)', 1, 80, 'LECTURE_HALL', 'Projector, Smart Board, Sound System, AC'),
('LH-201', 'Block A (Main)', 2, 70, 'LECTURE_HALL', 'Projector, Whiteboard, AC'),
('LH-202', 'Block A (Main)', 2, 70, 'LECTURE_HALL', 'Projector, Whiteboard, AC'),
('B-101', 'Block B (CS/IT)', 1, 60, 'LECTURE_HALL', 'Smart Board, High-speed Wi-Fi, AC'),
('B-204', 'Block B (CS/IT)', 2, 60, 'LECTURE_HALL', 'Smart Board, High-speed Wi-Fi, AC'),
('B-301', 'Block B (CS/IT)', 3, 60, 'LECTURE_HALL', 'Projector, Smart Board, AC'),
('LAB-A1', 'Science & Tech Center', 1, 40, 'LAB', '40 High-end Linux Workstations, Gigabit LAN, Projector'),
('LAB-A2', 'Science & Tech Center', 1, 40, 'LAB', '40 High-end Windows Workstations, GPU cluster, Projector'),
('LAB-B1', 'Science & Tech Center', 2, 35, 'LAB', 'Electronics & IoT test benches, Oscilloscopes'),
('SEM-301', 'Block B (CS/IT)', 3, 45, 'SEMINAR_ROOM', 'Interactive Touch Display, Conference Mic System'),
('AUD-MAIN', 'University Auditorium', 1, 300, 'AUDITORIUM', 'Full Stage, Dual 4K Projectors, Dolby Audio, Stage Lighting')
ON CONFLICT (room_number) DO NOTHING;

-- Seed Standard Weekly Time Slots (Monday to Friday, 7 slots per day)
INSERT INTO time_slots (day_of_week, start_time, end_time, slot_label, slot_order) VALUES
('MONDAY', '09:00:00', '10:00:00', '09:00 - 10:00', 1),
('MONDAY', '10:00:00', '11:00:00', '10:00 - 11:00', 2),
('MONDAY', '11:00:00', '12:00:00', '11:00 - 12:00', 3),
('MONDAY', '12:00:00', '13:00:00', '12:00 - 13:00', 4),
('MONDAY', '14:00:00', '15:00:00', '14:00 - 15:00', 5),
('MONDAY', '15:00:00', '16:00:00', '15:00 - 16:00', 6),
('MONDAY', '16:00:00', '17:00:00', '16:00 - 17:00', 7),

('TUESDAY', '09:00:00', '10:00:00', '09:00 - 10:00', 1),
('TUESDAY', '10:00:00', '11:00:00', '10:00 - 11:00', 2),
('TUESDAY', '11:00:00', '12:00:00', '11:00 - 12:00', 3),
('TUESDAY', '12:00:00', '13:00:00', '12:00 - 13:00', 4),
('TUESDAY', '14:00:00', '15:00:00', '14:00 - 15:00', 5),
('TUESDAY', '15:00:00', '16:00:00', '15:00 - 16:00', 6),
('TUESDAY', '16:00:00', '17:00:00', '16:00 - 17:00', 7),

('WEDNESDAY', '09:00:00', '10:00:00', '09:00 - 10:00', 1),
('WEDNESDAY', '10:00:00', '11:00:00', '10:00 - 11:00', 2),
('WEDNESDAY', '11:00:00', '12:00:00', '11:00 - 12:00', 3),
('WEDNESDAY', '12:00:00', '13:00:00', '12:00 - 13:00', 4),
('WEDNESDAY', '14:00:00', '15:00:00', '14:00 - 15:00', 5),
('WEDNESDAY', '15:00:00', '16:00:00', '15:00 - 16:00', 6),
('WEDNESDAY', '16:00:00', '17:00:00', '16:00 - 17:00', 7),

('THURSDAY', '09:00:00', '10:00:00', '09:00 - 10:00', 1),
('THURSDAY', '10:00:00', '11:00:00', '10:00 - 11:00', 2),
('THURSDAY', '11:00:00', '12:00:00', '11:00 - 12:00', 3),
('THURSDAY', '12:00:00', '13:00:00', '12:00 - 13:00', 4),
('THURSDAY', '14:00:00', '15:00:00', '14:00 - 15:00', 5),
('THURSDAY', '15:00:00', '16:00:00', '15:00 - 16:00', 6),
('THURSDAY', '16:00:00', '17:00:00', '16:00 - 17:00', 7),

('FRIDAY', '09:00:00', '10:00:00', '09:00 - 10:00', 1),
('FRIDAY', '10:00:00', '11:00:00', '10:00 - 11:00', 2),
('FRIDAY', '11:00:00', '12:00:00', '11:00 - 12:00', 3),
('FRIDAY', '12:00:00', '13:00:00', '12:00 - 13:00', 4),
('FRIDAY', '14:00:00', '15:00:00', '14:00 - 15:00', 5),
('FRIDAY', '15:00:00', '16:00:00', '15:00 - 16:00', 6),
('FRIDAY', '16:00:00', '17:00:00', '16:00 - 17:00', 7)
ON CONFLICT (day_of_week, start_time, end_time) DO NOTHING;

-- Seed Baseline Timetable Entries using active sections and available classrooms
WITH indexed_classrooms AS (
    SELECT id, row_number() OVER (ORDER BY room_number) - 1 AS cr_idx
    FROM classrooms
    WHERE room_type = 'LECTURE_HALL'
),
indexed_sections AS (
    SELECT s.id, s.course_id, s.faculty_id, s.academic_term_id, row_number() OVER (ORDER BY s.id) AS rn
    FROM sections s
    WHERE s.faculty_id IS NOT NULL
    LIMIT 20
),
indexed_slots AS (
    SELECT ts.id, row_number() OVER (ORDER BY ts.day_of_week, ts.slot_order) AS ts_rn
    FROM time_slots ts
    WHERE ts.slot_order IN (1, 2, 3, 5)
)
INSERT INTO timetable_entries (academic_term_id, section_id, course_id, faculty_id, classroom_id, time_slot_id, recurrence_type, status)
SELECT 
    s.academic_term_id,
    s.id AS section_id,
    s.course_id,
    COALESCE(s.faculty_id, (SELECT id FROM faculty LIMIT 1)) AS faculty_id,
    cr.id AS classroom_id,
    ts.id AS time_slot_id,
    'WEEKLY',
    'ACTIVE'
FROM indexed_sections s
JOIN indexed_slots ts ON ((s.rn - 1) % 15 + 1) = ts.ts_rn
LEFT JOIN indexed_classrooms cr ON cr.cr_idx = ((s.rn - 1) % NULLIF((SELECT COUNT(*) FROM indexed_classrooms), 0));
