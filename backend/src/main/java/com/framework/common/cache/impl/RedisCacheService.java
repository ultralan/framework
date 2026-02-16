package com.framework.common.cache.impl;

import cn.hutool.json.JSONUtil;
import com.framework.common.cache.CacheProperties;
import com.framework.common.cache.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redis 缓存实现
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisCacheService implements CacheService {

    private final StringRedisTemplate redisTemplate;
    private final CacheProperties cacheProperties;

    @Override
    public <T> T get(String key, Class<T> clazz) {
        String fullKey = buildKey(key);
        String json = redisTemplate.opsForValue().get(fullKey);
        if (json == null) {
            return null;
        }
        try {
            return JSONUtil.toBean(json, clazz);
        } catch (Exception e) {
            log.warn("缓存反序列化失败，key={}", fullKey, e);
            return null;
        }
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader) {
        return get(key, clazz, loader, cacheProperties.getDefaultExpireSeconds());
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader, long expireSeconds) {
        T value = get(key, clazz);
        if (value != null) {
            return value;
        }
        // 加锁防止缓存击穿
        String lockKey = fullKey(key) + ":lock";
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", 10, TimeUnit.SECONDS);
        if (Boolean.TRUE.equals(locked)) {
            try {
                // 双重检查
                value = get(key, clazz);
                if (value != null) {
                    return value;
                }
                value = loader.get();
                if (value != null) {
                    set(key, value, expireSeconds);
                }
            } finally {
                redisTemplate.delete(lockKey);
            }
        } else {
            // 未获取到锁，短暂等待后重试
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return get(key, clazz);
        }
        return value;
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
        String fullKey = buildKey(key);
        String json = JSONUtil.toJsonStr(value);
        redisTemplate.opsForValue().set(fullKey, json, expireSeconds, TimeUnit.SECONDS);
    }

    @Override
    public void delete(String key) {
        redisTemplate.delete(buildKey(key));
    }

    @Override
    public void deleteByPrefix(String prefix) {
        String fullPrefix = buildKey(prefix) + "*";
        Set<String> keys = redisTemplate.keys(fullPrefix);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    @Override
    public boolean hasKey(String key) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(buildKey(key)));
    }

    @Override
    public boolean expire(String key, long seconds) {
        return Boolean.TRUE.equals(redisTemplate.expire(buildKey(key), seconds, TimeUnit.SECONDS));
    }

    private String buildKey(String key) {
        return cacheProperties.getKeyPrefix() + key;
    }

    private String fullKey(String key) {
        return buildKey(key);
    }
}
