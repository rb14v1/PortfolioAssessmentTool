package com.version1.pat.customer.portfolio.datacentre;

import javax.persistence.*;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.version1.pat.customer.Customer;
import com.version1.pat.util.ExcelColumn;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.springframework.util.StringUtils;

@Entity
@Table(name = "data_centre")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class DataCentre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    @ExcelColumn(name = "Id")
    private Long id;

    @Column
    @ExcelColumn(name = "Name")
    private String name;

    @Column
    @ExcelColumn(name = "Location")
    private String location;

    @Column
    @ExcelColumn(name = "Carbon Intensity")
    private Short carbonIntensity;

    @Column
    @ExcelColumn(name = "Pue")
    private BigDecimal pue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonIgnore
    private Customer customer;

    public boolean hasAllFields(){
        return StringUtils.hasText(name) && carbonIntensity!=null && pue!=null;
    }
}