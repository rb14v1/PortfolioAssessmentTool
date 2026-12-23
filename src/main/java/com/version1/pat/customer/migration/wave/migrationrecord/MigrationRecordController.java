package com.version1.pat.customer.migration.wave.migrationrecord;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.validation.ValidationService;
import java.util.List;
import javax.validation.Valid;
import javax.validation.Validator;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers/{customerId}/migrations/{migrationId}/waves/{waveId}/migrationrecords")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class MigrationRecordController {

  @Autowired
  private ValidationService validationService;
  @Autowired
  private MigrationRecordService migrationRecordService;

  private static Validator validator;

  @PostMapping
  public ResponseEntity<List<MigrationRecord>> createMigrationRecords(
      @PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId,
      @PathVariable @NotNull Long waveId,
      @RequestBody @NotNull List<MigrationRecordDto> migrationRecordDto) {
    try {
      log.info(
          "Creating migration records");
      List<MigrationRecord> migrationRecords = migrationRecordService.createMigrationRecords(
          migrationRecordDto, waveId, migrationId, customerId);
      return new ResponseEntity<List<MigrationRecord>>(migrationRecords, HttpStatus.CREATED);
    } catch (Exception e) {
      log.error(
          "Exception occurred while creating migration records",
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping
  public List<MigrationRecordDetail> getMigrationRecords(@PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId,
      @PathVariable @NotNull Long waveId) {
    try {
      log.info("Fetching List of migration records present for wave with id " + waveId
          + " and migration project with id " + migrationId);
      return migrationRecordService.getMigrationRecords(customerId, migrationId, waveId);
    } catch (Exception e) {
      log.error("Failed to fetch List of migration records for wave with id " + waveId
          + " and migration project with id " + migrationId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @GetMapping("/{recordId}")
  public MigrationRecord getMigrationRecordById(@PathVariable @NotNull Long recordId) {
    try {
      log.info("Fetching migration record details for " + recordId);
      return migrationRecordService.getMigrationRecordById(recordId);
    } catch (Exception e) {
      log.error("Failed to fetch migration record details for " + recordId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @PatchMapping
  public ResponseEntity<Object> updateMigrationRecords(@PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId, @PathVariable @NotNull Long waveId,
      @Valid @RequestBody @NotNull List<MigrationRecordDto> migrationRecordsDtoListToUpdate) {
    try {
      log.info("Updating migration record details for customer with id " + customerId
          + " and migration with id " + migrationId);
      migrationRecordService.updateMigrationRecords(migrationRecordsDtoListToUpdate, customerId, migrationId,
          waveId);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error("Exception occurred while updating migration record details for customer with id "
              + customerId + " and migration with id " + migrationId,
          e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }

  @DeleteMapping
  public ResponseEntity<Object> deleteMigrationRecords(
      @RequestBody @NotNull List<MigrationRecord> migrationRecordsToDelete,
      @PathVariable @NotNull Long customerId,
      @PathVariable @NotNull Long migrationId, @PathVariable @NotNull Long waveId) {
    try {
      log.info(
          "Deleting migration records related to customer " + customerId + " and migration "
              + migrationId + " and wave " + waveId);
      migrationRecordService.deleteMigrationRecords(migrationRecordsToDelete, customerId,
          migrationId, waveId);
      return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
    } catch (Exception e) {
      log.error(
          "Exception occurred while deleting migration records related to customer "
              + customerId + " and migration " + migrationId + " and wave " + waveId, e);
      throw new ApiException(e.getLocalizedMessage());
    }
  }
}
