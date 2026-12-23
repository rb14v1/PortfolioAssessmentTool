package com.version1.pat.features;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.persistence.*;

@Entity
@Table(name = "pat_features")
@Getter
@Setter
@NoArgsConstructor
public class PATFeature {

    @Id
    @Enumerated(EnumType.STRING)
    @Column
    private Feature name;

    @Column
    private Boolean isEnabled;
}
