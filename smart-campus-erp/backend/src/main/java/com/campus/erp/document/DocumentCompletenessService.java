package com.campus.erp.document;

import com.campus.erp.student.Student;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class DocumentCompletenessService {

    private final StudentDocumentRepository documentRepository;

    public DocumentCompletenessService(StudentDocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public DocumentCompletenessDTO calculateCompleteness(Student student) {
        if (student == null) {
            return new DocumentCompletenessDTO();
        }

        int currentSemester = (student.getSemester() != null && student.getSemester() >= 1) ? Math.min(8, student.getSemester()) : 1;

        // 1. Build List of Required Documents for this Student
        List<MissingDocumentItemDTO> allRequired = new ArrayList<>();
        allRequired.add(new MissingDocumentItemDTO(DocumentType.CLASS_10_MARKSHEET, "Class 10 Marksheet", true, 0, "Secondary school certificate & marksheet"));
        allRequired.add(new MissingDocumentItemDTO(DocumentType.CLASS_12_MARKSHEET, "Class 12 Marksheet", true, 0, "Higher secondary school certificate & marksheet"));

        for (int s = 1; s <= currentSemester; s++) {
            DocumentType semType = DocumentType.forSemester(s);
            allRequired.add(new MissingDocumentItemDTO(semType, "Semester " + s + " Marksheet", true, s, "Official university grade sheet for Semester " + s));
        }

        // 2. Fetch student's existing documents
        List<StudentDocument> studentDocs = documentRepository.findByStudentId(student.getId());
        Map<DocumentType, StudentDocument> docMap = new HashMap<>();
        for (StudentDocument doc : studentDocs) {
            // Count valid/issued/approved docs
            if (doc.getStatus() == DocumentStatus.ISSUED || doc.getStatus() == DocumentStatus.APPROVED) {
                docMap.put(doc.getDocumentType(), doc);
            }
        }

        // 3. Compute missing documents
        List<MissingDocumentItemDTO> missing = new ArrayList<>();
        int missingMandatory = 0;

        for (MissingDocumentItemDTO req : allRequired) {
            if (!docMap.containsKey(req.getDocumentType())) {
                missing.add(req);
                if (req.isMandatory()) {
                    missingMandatory++;
                }
            }
        }

        int totalRequired = allRequired.size();
        int uploadedCount = totalRequired - missing.size();
        double pct = totalRequired > 0 ? (uploadedCount * 100.0) / totalRequired : 0.0;
        pct = Math.round(pct * 10.0) / 10.0;

        String profileStatus;
        if (pct >= 100.0) {
            profileStatus = "COMPLETE";
        } else if (pct >= 75.0 && docMap.containsKey(DocumentType.CLASS_10_MARKSHEET) && docMap.containsKey(DocumentType.CLASS_12_MARKSHEET)) {
            profileStatus = "ALMOST_COMPLETE";
        } else {
            profileStatus = "MISSING_MANDATORY";
        }

        DocumentCompletenessDTO dto = new DocumentCompletenessDTO();
        dto.setStudentId(student.getId());
        dto.setStudentName(student.getFullName());
        dto.setEnrollmentNo(student.getEnrollmentNo());
        dto.setCurrentSemester(currentSemester);
        if (student.getDepartment() != null) {
            dto.setDepartmentName(student.getDepartment().getName());
        }
        dto.setTotalRequiredDocuments(totalRequired);
        dto.setUploadedDocumentsCount(uploadedCount);
        dto.setVerifiedDocumentsCount((int) studentDocs.stream().filter(d -> d.getVerifiedAt() != null).count());
        dto.setMissingDocumentsCount(missing.size());
        dto.setMissingMandatoryCount(missingMandatory);
        dto.setCompletionPercentage(pct);
        dto.setProfileStatus(profileStatus);
        dto.setUploadedDocuments(studentDocs.stream().map(StudentDocumentDTO::new).toList());
        dto.setMissingDocuments(missing);
        dto.setAllRequiredDocuments(allRequired);

        return dto;
    }
}
