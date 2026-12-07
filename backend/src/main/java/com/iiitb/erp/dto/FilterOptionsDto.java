package com.iiitb.erp.dto;

import java.util.List;

/** Values for the filter dropdowns of the history page. */
public record FilterOptionsDto(List<OrganisationDto> organisations,
                               List<DomainDto> domains,
                               List<Integer> years) {
}
