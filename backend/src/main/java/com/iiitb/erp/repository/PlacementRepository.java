package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Placement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementRepository extends JpaRepository<Placement, Integer> {

    /** All offers of an organisation with their applications, applicants and domains: one query. */
    @Query("""
            select distinct p from Placement p
            left join fetch p.applications a
            left join fetch a.student s
            left join fetch s.domain
            where p.organisation.id = :orgId
            order by p.id
            """)
    List<Placement> findWithApplicationsByOrganisation(@Param("orgId") Integer orgId);
}
