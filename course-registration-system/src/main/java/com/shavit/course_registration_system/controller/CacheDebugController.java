package com.shavit.course_registration_system.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/debug")
@RequiredArgsConstructor
public class CacheDebugController {

    private final CacheManager cacheManager;

    @GetMapping("/cache-content")
    public Map<String, Object> getAllCaches() {
        Map<String, Object> allCaches = new HashMap<>();

        for (String cacheName : cacheManager.getCacheNames()) {
            Cache cache = cacheManager.getCache(cacheName);
            if (cache != null) {
                allCaches.put(cacheName, cache.getNativeCache());
            }
        }

        return allCaches;
    }
}