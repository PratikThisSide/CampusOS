package com.campus.erp.student;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record StudentSelfUpdateRequest(
    @Size(max = 15, message = "Phone must not exceed 15 digits")
    String phone,

    @Size(max = 255, message = "Address must not exceed 255 characters")
    String address,

    @Size(max = 100, message = "Emergency contact must not exceed 100 characters")
    String emergencyContact,

    LocalDate dateOfBirth,

    @Pattern(regexp = "^(MALE|FEMALE|OTHER)?$", message = "Gender must be MALE, FEMALE, or OTHER")
    String gender,

    @Size(max = 500, message = "Photo URL must not exceed 500 characters")
    String profilePhotoUrl
) {}
