package com.myitzone.entity;
import jakarta.persistence.*;
import lombok.*;
import java.util.List;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppGroup {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToOne
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "admin_id")
    private CompanyAdmin createdByAdmin;

    @ManyToOne
    private AppModule module;

    private String subModuleName;

    @OneToMany(mappedBy = "appGroup", cascade = CascadeType.ALL)
    private List<SubGroup> subGroups;

    @ManyToOne
    private Company company;
}
