package com.version1.pat.customer.portfolio.application.technology;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.portfolio.application.Application;
import com.version1.pat.util.ExcelColumn;
import lombok.*;

import javax.persistence.*;
import java.util.Date;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

@Entity
@Table(name = "technologies")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class Technology {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    @ExcelColumn(name = "Id")
    private Long id;

    @Column
    @ExcelColumn(name = "Name")
    private String name;

    @Column
    @ExcelColumn(name = "Version")
    private String version;

    @Column
    @ExcelColumn(name = "Health Rag (Derived)")
    private String healthRagDerived;

    @Column
    @ExcelColumn(name = "Support Status")
    private String supportStatus;

    @Column
    @ExcelColumn(name = "End of Life Date (dd/mm/yyyy)")
    @JsonFormat(pattern = DATE_FORMAT)
    private Date endOfLifeDate;

    @ManyToOne
    @JoinColumn(name = "application_id")
    @JsonIgnore
    private Application application;

    @ExcelColumn(name = "Application Id")
    public Long getApplicationId() {
        return application != null ? application.getId() : null;
    }

    @PreRemove
    public void removeTechnology() {
        if (this.application != null) {
            this.setApplication(null);
        }
    }
}
