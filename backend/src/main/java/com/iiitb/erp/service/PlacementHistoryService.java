package com.iiitb.erp.service;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.entity.AlumniOrganisation;
import com.iiitb.erp.entity.Organisation;
import com.iiitb.erp.entity.Placement;
import com.iiitb.erp.entity.Student;
import com.iiitb.erp.exception.BadRequestException;
import com.iiitb.erp.exception.ResourceNotFoundException;
import com.iiitb.erp.mapper.PlacementMapper;
import com.iiitb.erp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Use case 8.7: read-only, so every method runs in a read-only transaction. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PlacementHistoryService {

    private final StudentRepository studentRepository;
    private final OrganisationRepository organisationRepository;
    private final DomainRepository domainRepository;
    private final PlacementRepository placementRepository;
    private final PlacementStudentRepository placementStudentRepository;
    private final AlumniOrganisationRepository alumniOrganisationRepository;
    private final PlacementMapper mapper;

    /** History of all placed/unplaced students, filtered. Matching nobody is a 200 with an empty list. */
    public PlacementHistoryDto getHistory(PlacementStatus status, Integer organisationId,
                                          Integer year, Integer domainId) {
        if (status == PlacementStatus.UNPLACED && organisationId != null) {
            throw new BadRequestException("Organisation filter cannot be combined with status UNPLACED");
        }
        if (organisationId != null && !organisationRepository.existsById(organisationId)) {
            throw new ResourceNotFoundException("Organisation " + organisationId + " not found");
        }
        if (domainId != null && !domainRepository.existsById(domainId)) {
            throw new ResourceNotFoundException("Domain " + domainId + " not found");
        }

        List<PlacementHistoryRowDto> rows =
                studentRepository.findHistory(status.name(), organisationId, year, domainId);
        int placed = (int) rows.stream().filter(r -> PlacementStatus.PLACED.name().equals(r.status())).count();
        double percent = rows.isEmpty() ? 0.0 : Math.round(placed * 1000.0 / rows.size()) / 10.0;
        return new PlacementHistoryDto(rows.size(), placed, rows.size() - placed, percent, rows);
    }

    public FilterOptionsDto getFilterOptions() {
        return new FilterOptionsDto(
                getOrganisations(),
                domainRepository.findAllByOrderByProgramAscBatchAsc().stream().map(mapper::toDto).toList(),
                studentRepository.findGraduationYears());
    }

    public List<OrganisationDto> getOrganisations() {
        return organisationRepository.findAllByOrderByNameAsc().stream().map(mapper::toDto).toList();
    }

    /** Selected organisation: its offers, every application to them, and alumni presently working there. */
    public OrganisationHistoryDto getOrganisationHistory(Integer organisationId, boolean includeContacts) {
        Organisation org = findOrganisation(organisationId);
        List<Placement> offers = placementRepository.findWithApplicationsByOrganisation(organisationId);
        List<AlumniOrganisation> alumni = alumniOrganisationRepository.findCurrentByOrganisation(organisationId);
        return mapper.toOrganisationHistory(org, offers, alumni, includeContacts);
    }

    public List<AlumniDto> getCurrentAlumni(Integer organisationId, boolean includeContacts) {
        findOrganisation(organisationId);
        return alumniOrganisationRepository.findCurrentByOrganisation(organisationId).stream()
                .map(ao -> mapper.toAlumniDto(ao, includeContacts))
                .toList();
    }

    /** The logged-in student's own status and applications. */
    public MyPlacementDto getMyPlacement(String email) {
        Student student = studentRepository.findByEmailWithPlacement(email)
                .orElseThrow(() -> new ResourceNotFoundException("No student record found for " + email));
        return mapper.toMyPlacement(student, placementStudentRepository.findByStudentWithOffer(student.getId()));
    }

    private Organisation findOrganisation(Integer organisationId) {
        return organisationRepository.findById(organisationId)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation " + organisationId + " not found"));
    }
}
