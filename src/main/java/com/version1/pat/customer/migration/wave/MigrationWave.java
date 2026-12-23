package com.version1.pat.customer.migration.wave;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationRecord;
import com.version1.pat.customer.migration.wave.migrationrecord.MigrationStatus;
import java.util.Date;
import java.util.Set;
import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "migration_waves")
@Getter
@Setter
public class MigrationWave {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column
    private String name;

    @Enumerated(EnumType.STRING)
    @Column
    private MigrationStatus status;

    @Column(name = "predicted_start_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date predictedStartDate;

    @Column(name = "predicted_end_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date predictedEndDate;

    @Column(name = "actual_start_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date actualStartDate;

    @Column(name = "actual_end_date")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date actualEndDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "migration_id")
    @JsonIgnore
    private Migration migration;

    @JsonIgnore
    @OneToMany(mappedBy = "migrationWave", cascade = CascadeType.ALL)
    private Set<MigrationRecord> migrationRecords;
}
