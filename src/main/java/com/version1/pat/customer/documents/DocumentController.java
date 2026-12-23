package com.version1.pat.customer.documents;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.changelog.ChangeLog;
import com.version1.pat.customer.changelog.ChangeLogService;
import com.version1.pat.customer.user.authorization.ExcludeFromAuthorisationCheck;
import com.version1.pat.notifications.NotificationsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class DocumentController {

  @Autowired
  private DocumentService documentService;

  @Autowired
  private NotificationsService notificationsService;

  @Autowired
  private ChangeLogService changeLogService;

  @GetMapping("/customers/{customerId}/documents")
  public ResponseEntity<List<Document>> getDocumentsForCustomer(
      @PathVariable @NotNull Long customerId) {
    try {
      log.info("Fetching all documents associated with customer " + customerId);
      return ResponseEntity.ok(documentService.getDocumentsForCustomer(customerId));
    } catch (Exception e) {
      log.error("Failed to fetch documents associated with customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/customers/{customerId}/documents/{documentId}/file", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  public ResponseEntity<ByteArrayResource> downloadFile(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long documentId) throws IOException {
    try {
      log.info("Entered downloadFile");
      HttpHeaders header = new HttpHeaders();
      header.setContentType(MediaType.APPLICATION_OCTET_STREAM);
      header.set(HttpHeaders.CONTENT_DISPOSITION,
          "attachment; filename=PortfolioExcelTemplate.xlsx");
      byte[] stream = documentService.downloadDoc(customerId, documentId);
      return new ResponseEntity<>(new ByteArrayResource(stream), header, HttpStatus.OK);
    } catch (Exception e) {
      log.error("Exception occurred in downloadFile", e);
      throw new ApiException(e.getMessage());
    }
  }

  @PostMapping("/customers/{customerId}/documents")
  public ResponseEntity<Object> uploadDocument(@PathVariable @NotNull Long customerId,
      @RequestParam(value = "file") @NotNull MultipartFile file,
      @RequestParam(value = "fileType") @NotBlank String fileType,
      @RequestParam(value = "subFileType", required = false) String subFileType,
      @RequestParam(value = "dataCollectionDate", required = false) String dataCollectionDate,
      @RequestParam(value = "serverUtilizationStartDate", required = false) String serverUtilizationStartDate,
      @RequestParam(value = "serverUtilizationEndDate", required = false) String serverUtilizationEndDate,
      @RequestParam(value = "serverDependencyDataCollectionStart", required = false) String serverDependencyDataCollectionStart,
      @RequestParam(value = "serverDependencyDataCollectionEnd", required = false) String serverDependencyDataCollectionEnd) {
    try {
      log.info("File upload process initiated for customer " + customerId);
      documentService.uploadDocument(file, customerId, fileType,subFileType,dataCollectionDate,serverUtilizationStartDate,serverUtilizationEndDate, serverDependencyDataCollectionStart, serverDependencyDataCollectionEnd);
      return new ResponseEntity<Object>("Document upload is successful", HttpStatus.CREATED);
    } catch (Exception e) {
      log.error("Exception occurred while uploading document related to customer " + customerId,
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/documents/customer-data-template", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
  @ExcludeFromAuthorisationCheck
  public ResponseEntity<ByteArrayResource> downloadExcelTemplate() throws IOException {
    try {
      log.info("Entered downloadExcelTemplate");
      HttpHeaders header = new HttpHeaders();
      header.setContentType(MediaType.APPLICATION_OCTET_STREAM);
      header.set(HttpHeaders.CONTENT_DISPOSITION,
          "attachment; filename=PortfolioExcelTemplate.xlsx");
      byte[] stream = documentService.downloadExcelTemplate();
      return new ResponseEntity<>(new ByteArrayResource(stream), header, HttpStatus.CREATED);
    } catch (Exception e) {
      log.error("Exception occurred in downloadExcelTemplate", e);
      throw new ApiException(e.getMessage());
    }
  }

  @GetMapping(value = "/customers/{customerId}/documents/{documentId}/changelogs")
  public List<ChangeLog> getDocumentChangeLog(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long documentId) {
    try {
      log.info("Getting list of changelog records linked to customer " + customerId + " for document " + documentId);
      return changeLogService.getDocumentChangeLog(customerId, documentId);
    } catch (Exception e) {
      log.error("Exception occurred while getting list of changelog records linked to customer " + customerId + " for document " + documentId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping("/customers/{customerId}/documents/data-collection-dates")
  public ResponseEntity<DataCollectionDatesDto> getLatestDataCollectionDatesForCustomer(
          @PathVariable @NotNull Long customerId) {
    try {
      log.info("Fetching latest data collection dates from documents that are associated with customer " + customerId);
      return ResponseEntity.ok(documentService.getLatestDataCollectionDatesForCustomer(customerId));
    } catch (Exception e) {
      log.error("Failed to fetch latest data collection dates from documents that are associated with customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PatchMapping("/customers/{customerId}/documents/{documentId}")
  public ResponseEntity<Object> updateDocument(
          @PathVariable @NotNull Long customerId,
          @PathVariable @NotNull Long documentId,
          @RequestBody @NotNull DocumentDto dto) {
    try {
      log.info("Updating document " + documentId + " associated with customer " + customerId);
      documentService.updateDocument(customerId, documentId, dto);
      return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    } catch (Exception e) {
      log.error("Failed to update document " + documentId + " associated with customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/customers/{customerId}/documents/{documentId}/logs")
  public ResponseEntity<Map<String, Object>> getDocumentLogs(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long documentId) {
    try {
      log.info("Getting list of success/failure logs for document " + documentId + " linked to customer " + customerId);
      return ResponseEntity.ok(documentService.getDocumentLogs(customerId, documentId));
    } catch (Exception e) {
      log.error("Exception occurred while getting list of success/failure logs for document " + documentId + " linked to customer " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

}
