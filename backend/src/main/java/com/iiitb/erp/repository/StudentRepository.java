package com.iiitb.erp.repository;

import com.iiitb.erp.dto.PlacementHistoryRowDto;
import com.iiitb.erp.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    /**
     * Placement history of all students with every filter in ONE query.
     * Constructor projection straight into the DTO: no entities, no lazy loading, no N+1.
     * A null filter means "do not filter on it". placed = students.placement_id IS NOT NULL.
     */
    @Query("""
            select new com.iiitb.erp.dto.PlacementHistoryRowDto(
                s.id, s.rollNumber, s.firstName, s.lastName, s.graduationYear,
                d.id, d.program, d.batch,
                case when p.id is null then 'UNPLACED' else 'PLACED' end,
                o.id, o.name, p.profile, ps.appliedOn)
            from Student s
            left join s.domain d
            left join s.placement p
            left join p.organisation o
            left join PlacementStudent ps on ps.student = s and ps.placement = p
            where (:status = 'ALL'
                   or (:status = 'PLACED'   and p.id is not null)
                   or (:status = 'UNPLACED' and p.id is null))
              and (:orgId    is null or o.id = :orgId)
              and (:year     is null or s.graduationYear = :year)
              and (:domainId is null or d.id = :domainId)
            order by s.graduationYear desc, s.rollNumber
            """)
    List<PlacementHistoryRowDto> findHistory(@Param("status") String status,
                                             @Param("orgId") Integer orgId,
                                             @Param("year") Integer year,
                                             @Param("domainId") Integer domainId);

    @Query("select distinct s.graduationYear from Student s order by s.graduationYear desc")
    List<Integer> findGraduationYears();

    /** The logged-in student with domain, final offer and its organisation in one query. */
    @Query("""
            select s from Student s
            left join fetch s.domain
            left join fetch s.placement p
            left join fetch p.organisation
            where lower(s.email) = lower(:email)
            """)
    Optional<Student> findByEmailWithPlacement(@Param("email") String email);

    boolean existsByEmailIgnoreCase(String email);
}
