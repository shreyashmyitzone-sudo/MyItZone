package com.myitzone.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "account_contact")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountContact {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JsonIgnore
    private AccountMaster account;

    private String departmentType; // Sales / Purchase / Accounts
    private String prefix;
    private String contactName;
    private String email;
    private String mobile;

    private boolean whatsapp;
    private boolean outstanding;
    private boolean quotation;
    private boolean salesInvoice;
    private boolean salesChallan;
    // Add more flags if required
}
