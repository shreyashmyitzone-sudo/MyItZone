package com.myitzone.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "features")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Feature {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;   // e.g. "Export Report", "Create Transaction"

    @ManyToOne
    @JoinColumn(name = "module_id", nullable = false)
    private AppModule module; // ✅ belongs to AppModule
}
