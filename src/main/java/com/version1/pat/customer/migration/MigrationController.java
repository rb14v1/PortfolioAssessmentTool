package com.version1.pat.customer.migration;

import com.version1.pat.boot.exception.ApiException;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/customers/{customerId}/migrations")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class MigrationController {

  @Autowired
  private MigrationService migrationService;

  @GetMapping
  public List<Migration> getMigrations(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Fetching List of migrations present for customer with id " + customerId);
      return migrationService.getMigrations(customerId);
    } catch (Exception e) {
      log.error("Failed to fetch List of migrations for customer with id " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping("/{migrationId}")
  public Migration getMigrationById(@PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId) {
    try {
      log.info("Fetching migration project details for migration with id " + migrationId
          + " and customer with id " + customerId);
      return migrationService.getMigrationById(customerId, migrationId);
    } catch (Exception e) {
      log.error("Failed to fetch migration project details for " + migrationId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PostMapping
  public ResponseEntity<Migration> createMigration(@PathVariable @NotNull Long customerId,
      @RequestBody @NotNull MigrationDto migrationDto) {
    try {
      log.info("Creating new migration project with code " + migrationDto.getAtlasProjectCode()
          + " for customer with id " + customerId);
      Migration migration = migrationService.createMigration(migrationDto, customerId);
      return new ResponseEntity<Migration>(migration, HttpStatus.CREATED);
    } catch (Exception e) {
      log.error(
          "Exception occurred while creating new migration with code "
              + migrationDto.getAtlasProjectCode() + " for customer with id " + customerId,
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PatchMapping("/{migrationId}")
  public ResponseEntity<Object> updateMigration(@PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId,
      @RequestBody @NotNull MigrationDto migrationDto) {
    try {
      log.info("Updating migration project details for " + migrationId + " for customer with id "
          + customerId);
      migrationService.updateMigration(migrationDto, migrationId, customerId);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error("Exception occurred while updating migration project details for " + migrationId
              + " for customer with id " + customerId,
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @DeleteMapping("/{migrationId}")
  public ResponseEntity<Object> deleteMigration(@PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId) {
    log.info("Deleting migration project details for " + migrationId + " for customer with id "
          + customerId);
    try {
      migrationService.deleteMigration(customerId, migrationId);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error("Exception occurred while deleting migration project details for " + migrationId
              + " for customer with id " + customerId,
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/{migrationId}/download", produces = {
          MediaType.APPLICATION_OCTET_STREAM_VALUE})
  public ResponseEntity<ByteArrayResource> downloadMigrationAsExcel(
          @PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId) throws IOException {
    try {
      log.info("Entered downloadMigrationAsExcel for customer " + customerId + " for migration " + migrationId);
      ByteArrayOutputStream stream = new ByteArrayOutputStream();
      SXSSFWorkbook workbook = migrationService.downloadCustomerMigrationAsExcel(customerId, migrationId);
      HttpHeaders header = new HttpHeaders();
      header.setContentType(MediaType.APPLICATION_OCTET_STREAM);
      header.set(HttpHeaders.CONTENT_DISPOSITION,
              "attachment; filename=MigrationExcelTemplate.xlsx");
      workbook.write(stream);
      workbook.close();
      workbook.dispose();
      return new ResponseEntity<>(new ByteArrayResource(stream.toByteArray()), header, HttpStatus.CREATED);
    } catch (Exception e) {
      log.error("Exception occurred in downloadMigrationAsExcel for customer " + customerId + " for migration " + migrationId, e);
      throw new ApiException(e.getMessage());
    }
  }

  @PostMapping("/{migrationId}/upload")
  public ResponseEntity<Object> uploadCustomerMigrationDocument(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId, @RequestParam(value = "file") @NotNull MultipartFile file) {
    try {
      log.info("Migration offline template upload process initiated for customer " + customerId + " for migration " + migrationId);
      migrationService.uploadCustomerMigrationDocument(file, customerId, migrationId);
      return new ResponseEntity<Object>("Migration offline template document upload is successful", HttpStatus.CREATED);
    } catch (Exception e) {
      log.error("Exception occurred while uploading migration offline template document related to customer " + customerId + " for migration " + migrationId,
              e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/summary")
  public MigrationsSummaryDto getMigrationsSummaryForCustomer(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Fetching List of migration summary associated with customer with id " + customerId);
      return migrationService.getMigrationsSummaryForCustomer(customerId);
    } catch (Exception e) {
      log.error("Failed to fetch List of migration summary associated with customer with id " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping(value = "/migration-wise-summary")
  public List<MigrationWiseSummaryDto> getMigrationWiseSummaryForCustomer(@PathVariable @NotNull Long customerId) {
    try {
      log.info("Fetching List of detailed migration wise summary associated with customer with id " + customerId);
      return migrationService.getMigrationWiseSummaryForCustomer(customerId);
    } catch (Exception e) {
      log.error("Failed to fetch List of detailed migration wise summary associated with customer with id " + customerId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }
}
