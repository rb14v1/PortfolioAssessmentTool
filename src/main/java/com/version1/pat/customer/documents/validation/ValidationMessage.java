package com.version1.pat.customer.documents.validation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.documents.Document;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "document_validation_messages")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ValidationMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column
    private Long id;
    @Column
    private Long customerId;
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id")
    private Document document;
    @Column
    private Long recordId;
    @Column
    private String recordRef;
    @Column
    private String v1Ref;
    @Column
    private String sheetName;
    @Column
    private String columnName;
    @Column
    private String fieldName;
    @Column
    private String value;
    @Column
    private String newValue;
    @Column
    private String message;
    @Column
    @Enumerated(EnumType.STRING)
    private MessageType type;
}
