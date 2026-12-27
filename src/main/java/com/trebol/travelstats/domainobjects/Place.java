package com.trebol.travelstats.domainobjects;

import jakarta.persistence.ManyToOne;
import jakarta.persistence.FetchType;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.Data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
@Data
public class Place {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Float latitude;

    @Column(nullable = false)
    private Float longitude;

    // Owner of the record. Excluded from equals/toString to avoid loading the user lazily.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User user;
}
