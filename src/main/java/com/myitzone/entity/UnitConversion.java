package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UnitConversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String unitName;      // Box, Carton, Piece, etc.
    private Double factor;        // How many base units it contains

    @ManyToOne
    @JoinColumn(name = "company_id")
    private Company company;      // Optional, if conversions are company-specific
}
