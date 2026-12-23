package com.version1.pat.cache;

import com.version1.pat.boot.exception.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/cache")
@PreAuthorize("hasAnyAuthority('APPROLE_access_as_adf', 'APPROLE_access_as_user')")
@Validated
@Slf4j
public class CacheController {

    @Autowired
    private CacheService cacheService;

    @DeleteMapping
    public ResponseEntity<Object> deleteAllCaches() {
        try {
            log.info("Deleting all caches present in PAT application ");
            cacheService.deleteAllCaches();
            return ResponseEntity.ok("Successfully deleted all caches present in PAT application ");
        } catch (Exception e) {
            log.error("Exception occurred while deleting all caches present in PAT application ", e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }

    @DeleteMapping(value = "/{cacheName}")
    public ResponseEntity<Object> deleteCacheByName(@PathVariable @NotNull String cacheName) {
        try {
            log.info("Deleting all cached data present under name " + cacheName);
            cacheService.deleteCacheByName(cacheName);
            return ResponseEntity.ok("Successfully deleted all cached data present under name " + cacheName);
        } catch (Exception e) {
            log.error("Exception occurred while deleting cached data present under name " + cacheName, e);
            throw new ApiException(e.getLocalizedMessage());
        }
    }
}
