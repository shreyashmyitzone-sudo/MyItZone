package com.myitzone.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "account_settings")
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccountSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JsonIgnore
    private AccountMaster account;

    // Tab 3: ERP / Lock modules
    private Double creditLimit;
    private boolean hideInList;
    private boolean lockInvoice;
    private boolean lockChallan;
    private boolean lockQuotation;
    private Integer crDaysLocking;

    private String managedBy; // user id or name
    private Double commissionPercent;
    private String printingFileName;
    private boolean whatsappReminder;
    private Integer scheduleReminderDaysBefore;
}
