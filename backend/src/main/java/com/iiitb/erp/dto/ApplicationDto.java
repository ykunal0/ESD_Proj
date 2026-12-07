package com.iiitb.erp.dto;

import java.time.LocalDate;

/** One application (placement_student row). */
public record ApplicationDto(Integer applicationId,
                             Integer studentId,
                             String rollNumber,
                             String name,
                             String domain,
                             Integer graduationYear,
                             Integer offerId,
                             Integer organisationId,
                             String organisationName,
                             String profile,
                             String acceptance,
                             LocalDate date) {
}
