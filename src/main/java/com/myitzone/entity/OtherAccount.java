package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "other_account")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtherAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @ManyToOne
    @JoinColumn(name = "group_id")
    private AppGroup group;

    @ManyToOne
    @JoinColumn(name = "subgroup_id")
    private SubGroup subGroup;

    @Column(length = 500)
    private String description;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "created_by_admin_id")
    private CompanyAdmin createdByAdmin;
}