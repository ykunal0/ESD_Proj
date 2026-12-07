package com.iiitb.erp.controller;

import com.iiitb.erp.dto.AlumniDto;
import com.iiitb.erp.dto.OrganisationDto;
import com.iiitb.erp.dto.OrganisationHistoryDto;
import com.iiitb.erp.security.CurrentUserService;
import com.iiitb.erp.service.PlacementHistoryService;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/organisations")
@RequiredArgsConstructor
public class OrganisationController {
    private final PlacementHistoryService service;
    private final CurrentUserService currentUserService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<OrganisationDto> organisations() {
        return service.getOrganisations();
    }

    /** Selected organisation: offers + full application history + alumni presently working there. */
    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('ADMIN')")
    public OrganisationHistoryDto history(@PathVariable @Positive Integer id) {
        return service.getOrganisationHistory(id, true);
    }

    /** Alumni presently working there. Contact details only for ADMIN. */
    @GetMapping("/{id}/alumni")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public List<AlumniDto> alumni(@PathVariable @Positive Integer id) {
        return service.getCurrentAlumni(id, currentUserService.isAdmin());
    }
}
