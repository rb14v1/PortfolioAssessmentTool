package com.version1.pat.customer.portfolio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.changelog.EntityChangelogListener;
import com.version1.pat.customer.portfolio.entitycompleteness.EntityCompleteness;
import com.version1.pat.util.ExcelColumn;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Getter
@Setter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(onlyExplicitlyIncluded = true)
@MappedSuperclass
@EntityListeners(EntityChangelogListener.class)
public abstract class Entity implements EntityCompleteness {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @ToString.Include
    @EqualsAndHashCode.Include
    @ExcelColumn(name="Id")
    private Long id;

    @Column(name = "document_id")
    private Long documentId;

    @Embedded
    private AuditInfo auditInfo;

    @ExcelColumn(name="External Reference")
    @Column(name="external_ref", columnDefinition = "text")
    private String externalRef;

    @ExcelColumn(name="V1 Reference")
    @Column(name="v1_ref", columnDefinition = "text")
    @ToString.Include
    private String v1Ref;

    @ExcelColumn(name = "Data EntityCompleteness (Derived)")
    @Column(name = "data_completeness_derived")
    private Integer dataCompletenessDerived;

    @ExcelColumn(name = "In Scope?")
    @Column(name = "in_scope")
    private Boolean inScope;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    @JsonIgnore
    private Customer customer;

    public abstract EntityType getEntityType();

    public abstract String getEntityReference();

    public void touch(String userId) {
        this.getAuditInfo().setModifiedBy(userId);
        this.getAuditInfo().setLastModifiedDate(LocalDateTime.now(ZoneOffset.UTC));
    }
}
