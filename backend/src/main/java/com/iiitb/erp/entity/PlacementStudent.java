package com.iiitb.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

/** Application log: one row per (offer, student) with its outcome. */
@Entity
@Table(name = "placement_student")
@Getter
@Setter
@NoArgsConstructor
public class PlacementStudent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    /** Path to the CV file, never the file itself. */
    @Column(name = "cv_application")
    private String cvApplication;

    @Column(length = 500)
    private String about;

    /** Stored as VARCHAR (not a MySQL ENUM); the CHECK constraint limits the values. */
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private Acceptance acceptance;

    @Column(length = 500)
    private String comments;

    /** Column is called "date"; named appliedOn in Java so JPQL never says ps.date. */
    @Column(name = "date", nullable = false)
    private LocalDate appliedOn;
}
