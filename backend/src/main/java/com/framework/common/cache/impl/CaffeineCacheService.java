package com.framework.common.cache.impl;

import com.framework.common.cache.CacheProperties;
import com.framework.common.cache.CacheService;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;

import java.util.Set;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Caffeine 本地缓存实现
 * 注意：此类不标注@Component，由CacheConfig控制创建
 */
@Slf4j
public class CaffeineCacheService implements CacheService {

    private final CacheProperties cacheProperties;
    private Cache<String, Object> cache;

    public CaffeineCacheService(CacheProperties cacheProperties) {
        this.cacheProperties = cacheProperties;
    }

    public void init() {
        cache = Caffeine.newBuilder()
                .maximumSize(cacheProperties.getCaffeine().getMaximumSize())
                .expireAfterWrite(cacheProperties.getCaffeine().getExpireAfterWrite())
                .recordStats()
                .build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> clazz) {
        String fullKey = buildKey(key);
        Object value = cache.getIfPresent(fullKey);
        if (value == null) {
            return null;
        }
        try {
            return (T) value;
        } catch (ClassCastException e) {
            log.warn("缓存类型转换失败，key={}", fullKey);
            return null;
        }
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader) {
        return get(key, clazz, loader, cacheProperties.getDefaultExpireSeconds());
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader, long expireSeconds) {
        String fullKey = buildKey(key);
        // Caffeine 本身不支持按key设置过期时间，这里用get方法加载
        try {
            @SuppressWarnings("unchecked")
            T value = (T) cache.get(fullKey, k -> loader.get());
            return value;
        } catch (Exception e) {
            log.error("缓存加载失败，key={}", fullKey, e);
            return null;
        }
    }

    @Override
    public void set(String key, Object value) {
        set(key, value, cacheProperties.getDefaultExpireSeconds());
    }

    @Override
    public void set(String key, Object value, long expireSeconds) {
        if (value == null) {
            return;
        }
        // Caffeine 不支持按key设置过期时间，使用全局配置
        cache.put(buildKey(key), value);
    }

    @Override
    public void delete(String key) {
        cache.invalidate(buildKey(key));
    }

    @Override
    public void deleteByPrefix(String prefix) {
        String fullPrefix = buildKey(prefix);
        ConcurrentMap<String, Object> map = cache.asMap();
        Set<String> keysToDelete = map.keySet().stream()
                .filter(k -> k.startsWith(fullPrefix))
                .collect(Collectors.toSet());
        cache.invalidateAll(keysToDelete);
    }

    @Override
    public boolean hasKey(String key) {
        return cache.getIfPresent(buildKey(key)) != null;
    }

    @Override
    public boolean expire(String key, long seconds) {
        // Caffeine 不支持动态设置过期时间
        log.warn("Caffeine不支持动态设置过期时间，key={}", key);
        return false;
    }

    private String buildKey(String key) {
        return cacheProperties.getKeyPrefix() + key;
    }
}
