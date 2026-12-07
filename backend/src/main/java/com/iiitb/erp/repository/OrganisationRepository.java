package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrganisationRepository extends JpaRepository<Organisation, Integer> {
    List<Organisation> findAllByOrderByNameAsc();
}
