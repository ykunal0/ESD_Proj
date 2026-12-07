package com.iiitb.erp.dto;

import java.time.LocalDate;

/**
 * One row of the history list. Built directly by the JPQL constructor projection
 * in StudentRepository.findHistory, so the parameter order must match that query.
 */
public record PlacementHistoryRowDto(Integer studentId,
                                     String rollNumber,
                                     String firstName,
                                     String lastName,
                                     Integer graduationYear,
                                     Integer domainId,
                                     String program,
                                     String batch,
                                     String status,
                                     Integer organisationId,
                                     String organisationName,
                                     String profile,
                                     LocalDate placedOn) {
}
