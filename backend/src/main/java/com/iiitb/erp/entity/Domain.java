package com.iiitb.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "domains")
@Getter
@Setter
@NoArgsConstructor
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Integer id;

    @Column(nullable = false, length = 50)
    private String program;

    @Column(nullable = false, length = 10)
    private String batch;

    @Column(nullable = false)
    private Integer capacity;

    @Column(length = 100)
    private String qualification;

    /** e.g. "M.Tech CSE 2023" */
    public String getDisplayName() {
        return program + " " + batch;
    }
}
