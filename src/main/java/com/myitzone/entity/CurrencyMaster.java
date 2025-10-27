package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "currency_master")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CurrencyMaster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // Example: Indian Rupee

    @Column(nullable = false, unique = true)
    private String symbol; // Example: ₹ or USD $

    @Column(length = 500)
    private String description; // Example: Official currency of India
}