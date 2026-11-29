package com.campus.erp.document;

public enum DocumentType {
    CLASS_10_MARKSHEET("Class 10 Marksheet", true, 0),
    CLASS_12_MARKSHEET("Class 12 Marksheet", true, 0),
    SEMESTER_1_MARKSHEET("Semester 1 Marksheet", true, 1),
    SEMESTER_2_MARKSHEET("Semester 2 Marksheet", true, 2),
    SEMESTER_3_MARKSHEET("Semester 3 Marksheet", true, 3),
    SEMESTER_4_MARKSHEET("Semester 4 Marksheet", true, 4),
    SEMESTER_5_MARKSHEET("Semester 5 Marksheet", true, 5),
    SEMESTER_6_MARKSHEET("Semester 6 Marksheet", true, 6),
    SEMESTER_7_MARKSHEET("Semester 7 Marksheet", true, 7),
    SEMESTER_8_MARKSHEET("Semester 8 Marksheet", true, 8),
    BONAFIDE("Bonafide Certificate", false, 0),
    ID_CARD("Student ID Card", false, 0),
    ID_PROOF("Identity Proof", false, 0),
    FEE_RECEIPT("Fee Clearance Receipt", false, 0),
    TRANSCRIPT("Official Academic Transcript", false, 0),
    NO_DUES("Institutional No Dues Certificate", false, 0),
    CERTIFICATE("Degree / Merit Certificate", false, 0),
    OTHER("Supporting Document", false, 0);

    private final String displayName;
    private final boolean academic;
    private final int semester;

    DocumentType(String displayName, boolean academic, int semester) {
        this.displayName = displayName;
        this.academic = academic;
        this.semester = semester;
    }

    public String getDisplayName() { return displayName; }
    public boolean isAcademic() { return academic; }
    public int getSemester() { return semester; }

    public static DocumentType forSemester(int sem) {
        return switch (sem) {
            case 1 -> SEMESTER_1_MARKSHEET;
            case 2 -> SEMESTER_2_MARKSHEET;
            case 3 -> SEMESTER_3_MARKSHEET;
            case 4 -> SEMESTER_4_MARKSHEET;
            case 5 -> SEMESTER_5_MARKSHEET;
            case 6 -> SEMESTER_6_MARKSHEET;
            case 7 -> SEMESTER_7_MARKSHEET;
            case 8 -> SEMESTER_8_MARKSHEET;
            default -> OTHER;
        };
    }
}
