package com.version1.pat.customer.migration.wave;

import com.version1.pat.boot.exception.ApiException;
import com.version1.pat.customer.migration.Migration;
import com.version1.pat.customer.migration.MigrationService;
import java.util.List;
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
@RequestMapping("/api/customers/{customerId}/migrations/{migrationId}/waves")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class MigrationWaveController {

    @Autowired
    private MigrationWaveService migrationWaveService;

    @Autowired
    private MigrationService migrationService;

    @PostMapping
    public ResponseEntity<MigrationWave> createWave(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId, @RequestBody @NotNull MigrationWaveDto migrationWaveDto) {
        try{
            log.info("Linking list of dependencies to applications that are associated with discovery "
                    + migrationId);
            MigrationWave migrationWave = migrationWaveService.createWave(migrationWaveDto, migrationId, customerId);
            return new ResponseEntity<MigrationWave>(migrationWave, HttpStatus.CREATED);
        }catch (Exception e){
            log.error("Exception occurred while creating new wave with name" + migrationWaveDto.getName(),e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping("/{migrationWaveId}")
    public ResponseEntity<MigrationWave> getMigrationWaveById(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId, @PathVariable @NotNull Long migrationWaveId) {
        try {
            log.info("Fetching migrationWave by Id: " + migrationWaveId + " for Migration Id: " + migrationId );
            Migration migration = migrationService.getMigrationById(customerId, migrationId);

            return migration.getWaves().stream().filter(wave -> wave.getId().equals(migrationWaveId)).findFirst()
                .map(wave -> {return ResponseEntity.ok().body(wave);})
                .orElse(ResponseEntity.notFound().build());

        } catch (Exception e) {
            log.error("Exception occurred finding wave for migration " + migrationId + " with id " + migrationWaveId, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @GetMapping
    public List<MigrationWave> getMigrationWaves(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId) {
        try {
            log.info("Fetching List of migration waves present... ");
            return migrationWaveService.getMigrationWaves(migrationId, customerId);
        } catch (Exception e) {
            log.error("Failed to fetch List of migration waves... ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @PatchMapping("/{migrationWaveId}")
    public ResponseEntity<Object> updateMigrationWave(@PathVariable @NotNull Long customerId,
        @PathVariable @NotNull Long migrationId, @PathVariable @NotNull Long migrationWaveId,
        @RequestBody @NotNull MigrationWaveDto migrationWaveDto) {
        try {
            log.info("Updating migration wave details for " + migrationWaveId + " and for migration with id " + migrationId + " and for customer with id "
                + customerId);
            migrationWaveService.updateMigrationWave(migrationWaveDto, customerId, migrationId, migrationWaveId);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while updating migration project details for " + migrationId
                    + " for customer with id " + customerId,
                e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
    @DeleteMapping("/{migrationWaveId}")
    public ResponseEntity<Object> deleteMigrationWave(@PathVariable @NotNull Long customerId, @PathVariable @NotNull Long migrationId, @PathVariable @NotNull Long migrationWaveId) {
        log.info("Deleting migration wave details for wave with id " + migrationWaveId + " and migration with id " + migrationId + " and customer with id "
            + customerId);
        try {
            migrationWaveService.deleteMigrationWave(customerId,migrationId,migrationWaveId);
            return new ResponseEntity<Object>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            log.error("Exception occurred while deleting migration wave details for wave with id " + migrationWaveId + " and migration with id " + migrationId
                    + " and customer with id " + customerId,
                e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
