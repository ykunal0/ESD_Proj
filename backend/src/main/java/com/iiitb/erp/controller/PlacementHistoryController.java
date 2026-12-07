package com.iiitb.erp.controller;

import com.iiitb.erp.dto.FilterOptionsDto;
import com.iiitb.erp.dto.MyPlacementDto;
import com.iiitb.erp.dto.PlacementHistoryDto;
import com.iiitb.erp.dto.PlacementStatus;
import com.iiitb.erp.security.CurrentUserService;
import com.iiitb.erp.service.PlacementHistoryService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PlacementHistoryController {
    private final PlacementHistoryService service;
    private final CurrentUserService currentUserService;

    /** Dropdown values: organisations, domains, graduation years. */
    @GetMapping("/placement-history/filters")
    @PreAuthorize("hasRole('ADMIN')")
    public FilterOptionsDto filters() {
        return service.getFilterOptions();
    }

    /** History of all placed/unplaced students. Every parameter is optional. */
    @GetMapping("/placement-history")
    @PreAuthorize("hasRole('ADMIN')")
    public PlacementHistoryDto history(
            @RequestParam(defaultValue = "ALL") PlacementStatus status,
            @RequestParam(required = false) @Positive Integer organisationId,
            @RequestParam(required = false) @Min(2000) @Max(2100) Integer year,
            @RequestParam(required = false) @Positive Integer domainId) {
        return service.getHistory(status, organisationId, year, domainId);
    }

    /** Normal user (student): only their own placement status and applications. */
    @GetMapping("/me/placement")
    @PreAuthorize("hasRole('USER')")
    public MyPlacementDto myPlacement() {
        return service.getMyPlacement(currentUserService.currentEmail());
    }
}
