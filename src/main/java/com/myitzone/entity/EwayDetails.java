package com.myitzone.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class EwayDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String addressLine1;
    private String addressLine2;
    private String place;
    private String pinCode;
    private String stateCode;
    private String email;
    private String mobileNumber;
    private String loginUsername;
    private String password;

    @OneToOne(mappedBy = "ewayDetails")
    @JsonBackReference
    private Branch branch;

//    @OneToOne(mappedBy = "ewayDetails")
//    @JsonBackReference
//    private Branch branch;
}
