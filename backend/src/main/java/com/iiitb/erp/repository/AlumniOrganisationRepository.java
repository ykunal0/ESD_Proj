package com.iiitb.erp.repository;

import com.iiitb.erp.entity.AlumniOrganisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AlumniOrganisationRepository extends JpaRepository<AlumniOrganisation, Integer> {

    /** Alumni PRESENTLY working at the organisation: no leaving date, or one in the future. */
    @Query("""
            select ao from AlumniOrganisation ao
            join fetch ao.alumni a
            join fetch a.student s
            left join fetch s.domain
            where ao.organisation.id = :orgId
              and (ao.leavingDate is null or ao.leavingDate > current_date)
            order by ao.joiningDate, s.rollNumber
            """)
    List<AlumniOrganisation> findCurrentByOrganisation(@Param("orgId") Integer orgId);
}
