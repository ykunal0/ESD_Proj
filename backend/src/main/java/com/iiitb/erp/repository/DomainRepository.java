package com.iiitb.erp.repository;

import com.iiitb.erp.entity.Domain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DomainRepository extends JpaRepository<Domain, Integer> {
    List<Domain> findAllByOrderByProgramAscBatchAsc();
}
