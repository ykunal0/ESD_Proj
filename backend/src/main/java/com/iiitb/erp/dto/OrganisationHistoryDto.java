package com.iiitb.erp.dto;

import java.util.List;

/** Everything shown when an organisation is selected. */
public record OrganisationHistoryDto(OrganisationDto organisation,
                                     List<OfferDto> offers,
                                     List<ApplicationDto> applications,
                                     List<AlumniDto> currentAlumni) {
}
