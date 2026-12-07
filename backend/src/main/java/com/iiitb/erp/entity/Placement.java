package com.iiitb.erp.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.Set;

/** One offer made by an organisation (table "placement"). */
@Entity
@Table(name = "placement")
@Getter
@Setter
@NoArgsConstructor
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation", nullable = false)
    private Organisation organisation;

    @Column(nullable = false, length = 100)
    private String profile;

    @Column(length = 500)
    private String description;

    private Integer intake;

    @Column(name = "minimum_grade", precision = 4, scale = 2)
    private BigDecimal minimumGrade;

    /** Applications to this offer. A Set (not a List) so it can be fetch-joined without MultipleBagFetchException. */
    @OneToMany(mappedBy = "placement")
    private Set<PlacementStudent> applications = new LinkedHashSet<>();
}
