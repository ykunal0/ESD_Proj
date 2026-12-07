package com.iiitb.erp.mapper;

import com.iiitb.erp.dto.*;
import com.iiitb.erp.entity.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/** Entity -> DTO. Entities are never returned from the API. */
@Component
public class PlacementMapper {

    private static final Comparator<ApplicationDto> NEWEST_FIRST =
            Comparator.comparing(ApplicationDto::date, Comparator.nullsLast(Comparator.reverseOrder()))
                    .thenComparing(ApplicationDto::rollNumber);

    public OrganisationDto toDto(Organisation o) {
        return new OrganisationDto(o.getId(), o.getName(), o.getAddress());
    }

    public DomainDto toDto(Domain d) {
        return new DomainDto(d.getId(), d.getDisplayName(), d.getProgram(), d.getBatch());
    }

    public OfferDto toOfferDto(Placement p) {
        int selected = (int) p.getApplications().stream()
                .filter(a -> a.getAcceptance() == Acceptance.SELECTED)
                .count();
        return new OfferDto(p.getId(), p.getProfile(), p.getDescription(), p.getIntake(),
                p.getMinimumGrade(), p.getApplications().size(), selected);
    }

    public ApplicationDto toApplicationDto(PlacementStudent ps) {
        Student s = ps.getStudent();
        Placement p = ps.getPlacement();
        Organisation o = p.getOrganisation();
        return new ApplicationDto(ps.getId(), s.getId(), s.getRollNumber(), s.getFullName(),
                domainName(s.getDomain()), s.getGraduationYear(),
                p.getId(), o.getId(), o.getName(), p.getProfile(),
                ps.getAcceptance().name(), ps.getAppliedOn());
    }

    /** includeContacts = false hides email and phone (privacy for non-admins). */
    public AlumniDto toAlumniDto(AlumniOrganisation ao, boolean includeContacts) {
        Alumni a = ao.getAlumni();
        Student s = a.getStudent();
        return new AlumniDto(a.getId(), s.getFullName(), s.getRollNumber(), s.getGraduationYear(),
                domainName(s.getDomain()), ao.getPosition(), ao.getJoiningDate(),
                includeContacts ? a.getEmail() : null,
                includeContacts ? a.getContactNumber() : null);
    }

    public OrganisationHistoryDto toOrganisationHistory(Organisation org, List<Placement> offers,
                                                        List<AlumniOrganisation> alumni, boolean includeContacts) {
        List<OfferDto> offerDtos = offers.stream().map(this::toOfferDto).toList();
        List<ApplicationDto> applications = offers.stream()
                .flatMap(p -> p.getApplications().stream())
                .map(this::toApplicationDto)
                .sorted(NEWEST_FIRST)
                .toList();
        List<AlumniDto> alumniDtos = alumni.stream().map(ao -> toAlumniDto(ao, includeContacts)).toList();
        return new OrganisationHistoryDto(toDto(org), offerDtos, applications, alumniDtos);
    }

    public MyPlacementDto toMyPlacement(Student s, List<PlacementStudent> applications) {
        Placement p = s.getPlacement();
        Organisation o = p == null ? null : p.getOrganisation();
        var placedOn = p == null ? null : applications.stream()
                .filter(a -> a.getPlacement().getId().equals(p.getId()))
                .map(PlacementStudent::getAppliedOn)
                .findFirst()
                .orElse(null);
        return new MyPlacementDto(s.getRollNumber(), s.getFullName(), domainName(s.getDomain()),
                s.getGraduationYear(),
                p == null ? PlacementStatus.UNPLACED.name() : PlacementStatus.PLACED.name(),
                o == null ? null : o.getId(),
                o == null ? null : o.getName(),
                p == null ? null : p.getProfile(),
                placedOn,
                applications.stream().map(this::toApplicationDto).toList());
    }

    private static String domainName(Domain d) {
        return d == null ? null : d.getDisplayName();
    }
}
