package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "account_gst_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountGstDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JsonIgnore
    private AccountMaster account;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "gst_type_id")
    private GstTaxType gstType;

    private String arnNumber;       // Text field
    private LocalDate effectiveFrom; // W.E.F date
    private String itPanNo;        // IT PAN number
}
