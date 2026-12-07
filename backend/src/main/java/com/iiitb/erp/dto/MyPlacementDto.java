package com.iiitb.erp.dto;

import java.time.LocalDate;
import java.util.List;

/** The logged-in student's own placement status and applications. */
public record MyPlacementDto(String rollNumber,
                             String name,
                             String domain,
                             Integer graduationYear,
                             String status,
                             Integer organisationId,
                             String organisationName,
                             String profile,
                             LocalDate placedOn,
                             List<ApplicationDto> applications) {
}
