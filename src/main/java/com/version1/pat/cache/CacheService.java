package com.version1.pat.cache;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class CacheService {

    @Autowired
    private CacheManager cacheManager;

    public void deleteAllCaches() {
        log.info("Entered into deleteAllCaches() method to delete all caches present in PAT application ");
        cacheManager.getCacheNames().stream().forEach(cacheName -> deleteCacheByName(cacheName));
    }

    void deleteCacheByName(String cacheName) {
        log.info("Entered into deleteCacheByName() method to delete all cached data present under name " + cacheName);
        cacheManager.getCache(cacheName).clear();
    }
}
