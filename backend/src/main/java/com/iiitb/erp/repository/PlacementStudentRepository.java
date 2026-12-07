package com.iiitb.erp.repository;

import com.iiitb.erp.entity.PlacementStudent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PlacementStudentRepository extends JpaRepository<PlacementStudent, Integer> {

    /** Every application of one student, newest first. */
    @Query("""
            select ps from PlacementStudent ps
            join fetch ps.placement p
            join fetch p.organisation
            join fetch ps.student s
            left join fetch s.domain
            where s.id = :studentId
            order by ps.appliedOn desc, ps.id desc
            """)
    List<PlacementStudent> findByStudentWithOffer(@Param("studentId") Integer studentId);
}
