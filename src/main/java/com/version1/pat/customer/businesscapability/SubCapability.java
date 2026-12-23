package com.version1.pat.customer.businesscapability;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import lombok.*;

import javax.persistence.*;
import java.util.Set;

@Entity
@Table(name = "sub_capabilities")
@Getter
@Setter
@NoArgsConstructor
public class SubCapability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column
    private String name;

    @Column
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "business_capability_id")
    @JsonIgnore
    private BusinessCapability businessCapability;

    @JsonIgnore
    @OneToMany(mappedBy = "subCapability", cascade = CascadeType.ALL)
    private Set<SubCapabilityApp> applications;

    @Column(name = "health_rag")
    private String healthRAG;

    @Enumerated(EnumType.STRING)
    @Column
    private MigrationStatus migrationStatus;


    @PreRemove
    public void removeSubCapability(){
        if (this.applications != null) {
            this.applications.clear();
        }
        this.setBusinessCapability(null);
    }

}
