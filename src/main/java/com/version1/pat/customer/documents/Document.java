package com.version1.pat.customer.documents;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.version1.pat.customer.AuditInfo;
import com.version1.pat.customer.Customer;
import com.version1.pat.customer.documents.validation.ValidationMessage;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.apache.commons.io.FilenameUtils;

import javax.persistence.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static com.version1.pat.util.DateUtils.DATE_FORMAT;

@Entity
@Table(name = "documents")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Document {

  @Id
  @GeneratedValue(strategy = GenerationType.AUTO)
  @Column(columnDefinition = "serial")
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "customer_id", nullable = false)
  @JsonIgnore
  private Customer customer;

  @Embedded
  private AuditInfo auditInfo;

  @Column(columnDefinition = "text")
  private String documentType;

  @Column(columnDefinition = "text")
  private String documentPath;

  @Column(columnDefinition = "text")
  private String documentName;

  @Enumerated(EnumType.STRING)
  @Column
  private DocumentStatus documentStatus;

  @Column(columnDefinition = "text")
  private String adfOutput;

  @OneToMany(mappedBy = "document", orphanRemoval = true)
  private List<ValidationMessage> messages;

  @Column(columnDefinition = "text")
  @JsonFormat(pattern = DATE_FORMAT)
  private Date dataCollectionDate;

  @Column(columnDefinition = "text")
  @JsonFormat(pattern = DATE_FORMAT)
  private Date serverUtilizationStartDate;

  @Column(columnDefinition = "text")
  @JsonFormat(pattern = DATE_FORMAT)
  private Date serverUtilizationEndDate;

  @Column(columnDefinition = "text")
  private String bespokeMappingOutput;

  @Column(columnDefinition = "text")
  private String bespokeEtlOutput;

  @Column(columnDefinition = "text")
  private String userRecommendedMapping;

  public void updateDocumentNameAndDocumentPath(String originalFileName, String fileType, String reference){
    if (reference != null) {
      this.documentName = customer.getId() + "_" + this.getId() + "_" + reference + "_" +
              FilenameUtils.getBaseName(originalFileName) + "_" + new SimpleDateFormat(
              "yyyyMMddHHmmssSSS'.'").format(new Date()) + FilenameUtils.getExtension(originalFileName);

      this.documentPath =
              customer.getCustomerName() + "/" + customer.getId() + "/" + fileType + "/" + reference + "/" + this.documentName;
    } else {
      this.documentName = customer.getId() + "_" + this.getId() + "_" +
              FilenameUtils.getBaseName(originalFileName) + "_" + new SimpleDateFormat(
              "yyyyMMddHHmmssSSS'.'").format(new Date()) + FilenameUtils.getExtension(originalFileName);

      this.documentPath =
              customer.getCustomerName() + "/" + customer.getId() + "/" + fileType + "/" + this.documentName;
    }
  }
}

