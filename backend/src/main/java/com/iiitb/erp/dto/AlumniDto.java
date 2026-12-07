package com.iiitb.erp.dto;

import java.time.LocalDate;

/** An alumnus presently working at an organisation. email/contactNumber are null for non-admins. */
public record AlumniDto(Integer alumniId,
                        String name,
                        String rollNumber,
                        Integer graduationYear,
                        String domain,
                        String position,
                        LocalDate joiningDate,
                        String email,
                        String contactNumber) {
}
