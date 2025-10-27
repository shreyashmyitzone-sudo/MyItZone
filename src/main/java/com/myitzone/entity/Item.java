package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String description;

    private String moduleName;     // Example: "Module 123"
    private String subModuleName;  // Example: "Leads"

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;
}
