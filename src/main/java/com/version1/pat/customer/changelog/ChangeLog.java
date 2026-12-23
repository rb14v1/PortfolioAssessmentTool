package com.version1.pat.customer.changelog;

import lombok.*;

import javax.persistence.*;

@Entity
@Table(name = "customer_changelogs")
@Getter
@Setter
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeLog {

    @EmbeddedId
    private ChangeLogId id = new ChangeLogId();

    @Column(name="created_by")
    private String createdBy;

    @Column(name="entity_reference")
    private String entityReference;

    @Column(name="customer_id")
    private Long customerId;

    @Column(name="document_id")
    private Long documentId;

    @Enumerated(EnumType.STRING)
    @Column(name="change_type")
    private ChangeType changeType;

    @Column(name="change_contents")
    private String changeContents;
}
