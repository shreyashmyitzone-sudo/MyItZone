package com.myitzone.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SubGroup {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToOne
    @JsonIgnore
    private AppGroup appGroup;

    @ManyToOne
    @JsonIgnore
    private User createdBy;

    @ManyToOne
    @JsonIgnore
    private CompanyAdmin createdByAdmin;
}
