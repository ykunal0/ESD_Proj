package com.iiitb.erp;

import com.iiitb.erp.security.Roles;
import com.iiitb.erp.security.UserRoleResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.OidcLoginRequestPostProcessor;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Runs against the real MySQL database seeded by reset_db.ps1 (read-only: nothing is modified).
 * Seed data: 15 students, all passing out in 2026; 7 placed, 8 unplaced.
 */
@SpringBootTest
@AutoConfigureMockMvc
class PlacementHistoryApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    UserRoleResolver roleResolver;

    private static OidcLoginRequestPostProcessor admin() {
        return oidcLogin().idToken(t -> t.claim("email", "neha.kapoor@example.com"))
                .authorities(new SimpleGrantedAuthority(Roles.ROLE_ADMIN));
    }

    private static OidcLoginRequestPostProcessor student() {
        return oidcLogin().idToken(t -> t.claim("email", "rahul@example.com"))
                .authorities(new SimpleGrantedAuthority(Roles.ROLE_USER));
    }

    // ------------------------------------------------------------------ role mapping

    @Test
    void roleResolverMapsEmailsToRoles() {
        assertThat(roleResolver.resolveRole("neha.kapoor@example.com")).contains(Roles.ROLE_ADMIN);   // Outreach
        assertThat(roleResolver.resolveRole("NEHA.KAPOOR@example.com")).contains(Roles.ROLE_ADMIN);   // case-insensitive
        assertThat(roleResolver.resolveRole("karan.mehta@example.com")).contains(Roles.ROLE_USER);    // student
        assertThat(roleResolver.resolveRole("ravi.iyer@example.com")).isEqualTo(Optional.empty());    // Accounts
        assertThat(roleResolver.resolveRole("stranger@gmail.com")).isEqualTo(Optional.empty());
    }

    @Test
    void meReturnsRole() throws Exception {
        mvc.perform(get("/api/me").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.email").value("neha.kapoor@example.com"));
        mvc.perform(get("/api/me").with(student()))
                .andExpect(jsonPath("$.role").value("USER"));
    }

    // ------------------------------------------------------------------ normal flow

    @Test
    void fullHistory() throws Exception {
        mvc.perform(get("/api/placement-history").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(15))
                .andExpect(jsonPath("$.placed").value(7))
                .andExpect(jsonPath("$.unplaced").value(8))
                .andExpect(jsonPath("$.placementPercent").value(46.7))
                .andExpect(jsonPath("$.rows[*].graduationYear", everyItem(is(2026))));
    }

    @Test
    void filterByYear() throws Exception {
        mvc.perform(get("/api/placement-history").param("year", "2026").with(admin()))
                .andExpect(jsonPath("$.total").value(15))
                .andExpect(jsonPath("$.placed").value(7));
        // a valid year with no students is an empty list, not an error
        mvc.perform(get("/api/placement-history").param("year", "2025").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0));
    }

    @Test
    void filterByYearAndDomain() throws Exception {
        mvc.perform(get("/api/placement-history").param("year", "2026").param("domainId", "1").with(admin()))
                .andExpect(jsonPath("$.total").value(6))
                .andExpect(jsonPath("$.placed").value(3))
                .andExpect(jsonPath("$.rows[*].firstName",
                        containsInAnyOrder("Kunal", "Rahul", "Priya", "Karan", "Sneha", "Vikram")));
    }

    @Test
    void filterByOrganisation() throws Exception {
        mvc.perform(get("/api/placement-history").param("organisationId", "1").with(admin()))
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.rows[*].firstName", containsInAnyOrder("Karan", "Rohit", "Aditya")))
                .andExpect(jsonPath("$.rows[?(@.firstName=='Rohit')].placedOn").value(contains("2025-09-15")));
    }

    @Test
    void filterByStatus() throws Exception {
        mvc.perform(get("/api/placement-history").param("status", "UNPLACED").with(admin()))
                .andExpect(jsonPath("$.total").value(8))
                .andExpect(jsonPath("$.placed").value(0))
                .andExpect(jsonPath("$.rows[*].organisationName", everyItem(nullValue())));
    }

    @Test
    void filtersMatchingNobodyGiveEmptyList() throws Exception {
        mvc.perform(get("/api/placement-history").param("domainId", "5").param("status", "PLACED").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.placementPercent").value(0.0))
                .andExpect(jsonPath("$.rows", hasSize(0)));
    }

    @Test
    void filterOptions() throws Exception {
        mvc.perform(get("/api/placement-history/filters").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisations", hasSize(5)))
                .andExpect(jsonPath("$.domains", hasSize(5)))
                .andExpect(jsonPath("$.years", contains(2026)));
    }

    @Test
    void acmeOrganisationPage() throws Exception {
        mvc.perform(get("/api/organisations/1/history").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.organisation.name").value("Acme Systems"))
                .andExpect(jsonPath("$.offers", hasSize(2)))
                .andExpect(jsonPath("$.applications", hasSize(7)))
                .andExpect(jsonPath("$.applications[?(@.acceptance=='SELECTED')]", hasSize(3)))
                .andExpect(jsonPath("$.applications[?(@.acceptance=='REJECTED')]", hasSize(4)))
                // Karan LEFT Acme in Oct 2026: only Rohit and Aditya are presently working there
                .andExpect(jsonPath("$.currentAlumni[*].name", containsInAnyOrder("Rohit Verma", "Aditya Kulkarni")))
                .andExpect(jsonPath("$.currentAlumni[?(@.name=='Rohit Verma')].email").value(contains("rohit.v@example.org")));
    }

    @Test
    void orbitAlumniIncludeStudentUnplacedOnCampus() throws Exception {
        mvc.perform(get("/api/organisations/4/history").with(admin()))
                .andExpect(jsonPath("$.currentAlumni[*].name",
                        containsInAnyOrder("Karan Mehta", "Vikram Joshi", "Ananya Rao")));
    }

    @Test
    void organisationWithNoHistoryIsEmptyNotError() throws Exception {
        mvc.perform(get("/api/organisations/5/history").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.offers", hasSize(0)))
                .andExpect(jsonPath("$.applications", hasSize(0)))
                .andExpect(jsonPath("$.currentAlumni", hasSize(0)));
    }

    @Test
    void studentSeesOwnPlacement() throws Exception {
        mvc.perform(get("/api/me/placement").with(student()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rollNumber").value("MT2024002"))
                .andExpect(jsonPath("$.status").value("PLACED"))
                .andExpect(jsonPath("$.organisationName").value("Nimbus Analytics"))
                .andExpect(jsonPath("$.profile").value("ML Engineer"))
                .andExpect(jsonPath("$.applications", hasSize(1)));
    }

    @Test
    void studentSeesAlumniWithoutContacts() throws Exception {
        mvc.perform(get("/api/organisations/4/alumni").with(student()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[*].email", everyItem(nullValue())))
                .andExpect(jsonPath("$[*].contactNumber", everyItem(nullValue())));
        mvc.perform(get("/api/organisations").with(student()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(5)));
    }

    // ------------------------------------------------------------------ exception flows

    @Test
    void notLoggedInIs401() throws Exception {
        mvc.perform(get("/api/placement-history"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Please log in"));
    }

    @Test
    void studentCannotSeeFullHistory() throws Exception {
        mvc.perform(get("/api/placement-history").with(student())).andExpect(status().isForbidden());
        mvc.perform(get("/api/placement-history/filters").with(student())).andExpect(status().isForbidden());
        mvc.perform(get("/api/organisations/1/history").with(student())).andExpect(status().isForbidden());
    }

    @Test
    void adminHasNoOwnPlacement() throws Exception {
        mvc.perform(get("/api/me/placement").with(admin())).andExpect(status().isForbidden());
    }

    @Test
    void unknownOrganisationIs404() throws Exception {
        mvc.perform(get("/api/organisations/999/history").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Organisation 999 not found"));
        mvc.perform(get("/api/organisations/999/alumni").with(student()))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/placement-history").param("organisationId", "999").with(admin()))
                .andExpect(status().isNotFound());
    }

    @Test
    void unknownDomainIs404() throws Exception {
        mvc.perform(get("/api/placement-history").param("domainId", "999").with(admin()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Domain 999 not found"));
    }

    @Test
    void badParametersAre400() throws Exception {
        mvc.perform(get("/api/placement-history").param("year", "abc").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/placement-history").param("year", "1800").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/placement-history").param("status", "HIRED").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid value 'HIRED' for parameter 'status'"));
        mvc.perform(get("/api/placement-history").param("domainId", "-1").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/organisations/abc/history").with(admin()))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/organisations/0/history").with(admin()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void contradictoryFiltersAre400() throws Exception {
        mvc.perform(get("/api/placement-history")
                        .param("status", "UNPLACED").param("organisationId", "1").with(admin()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Organisation filter cannot be combined with status UNPLACED"));
    }

    @Test
    void unknownEndpointIs404() throws Exception {
        mvc.perform(get("/api/nope").with(admin())).andExpect(status().isNotFound());
    }
}
