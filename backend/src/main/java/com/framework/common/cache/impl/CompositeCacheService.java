package com.framework.common.cache.impl;

import com.framework.common.cache.CacheProperties;
import com.framework.common.cache.CacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 二级缓存实现（Caffeine L1 + Redis L2）
 * 注意：此类不标注@Component，由CacheConfig控制创建
 */
@Slf4j
public class CompositeCacheService implements CacheService {

    private final CacheProperties cacheProperties;
    private final StringRedisTemplate redisTemplate;

    private CaffeineCacheService l1Cache;
    private RedisCacheService l2Cache;

    public CompositeCacheService(CacheProperties cacheProperties, StringRedisTemplate redisTemplate) {
        this.cacheProperties = cacheProperties;
        this.redisTemplate = redisTemplate;
    }

    public void init() {
        // 创建独立的L1和L2实例
        l1Cache = new CaffeineCacheService(cacheProperties);
        l1Cache.init();
        l2Cache = new RedisCacheService(redisTemplate, cacheProperties);
        log.info("二级缓存初始化完成，L1: Caffeine, L2: Redis");
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        // 先查L1
        T value = l1Cache.get(key, clazz);
        if (value != null) {
            return value;
        }
        // 再查L2
        value = l2Cache.get(key, clazz);
        if (value != null) {
            // 回填L1
            l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
        }
        return value;
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader) {
        return get(key, clazz, loader, cacheProperties.getComposite().getL2ExpireSeconds());
    }

    @Override
    public <T> T get(String key, Class<T> clazz, Supplier<T> loader, long expireSeconds) {
        // 先查L1
        T value = l1Cache.get(key, clazz);
        if (value != null) {
            return value;
        }
        // 再查L2
        value = l2Cache.get(key, clazz);
        if (value != null) {
            l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
            return value;
        }
        // 加载数据
        String lockKey = key + ":lock";
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(
                cacheProperties.getKeyPrefix() + lockKey, "1", 10, TimeUnit.SECONDS);

        if (Boolean.TRUE.equals(locked)) {
            try {
                // 双重检查
                value = l1Cache.get(key, clazz);
                if (value != null) return value;
                value = l2Cache.get(key, clazz);
                if (value != null) {
                    l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
                    return value;
                }

                value = loader.get();
                if (value != null) {
                    // 写入两级缓存
                    l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
                    l2Cache.set(key, value, expireSeconds);
                }
            } finally {
                redisTemplate.delete(cacheProperties.getKeyPrefix() + lockKey);
            }
        } else {
            // 未获取锁，查L2或等待
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            value = l2Cache.get(key, clazz);
            if (value != null) {
                l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
            }
        }
        return value;
    }

    @Override
    public void set(String key, Object value) {
        set(key, value, cacheProperties.getComposite().getL2ExpireSeconds());
    }

    @Override
    public void set(String key, Object value, long expireSeconds) {
        if (value == null) return;
        // 写入两级缓存
        l1Cache.set(key, value, cacheProperties.getComposite().getL1ExpireSeconds());
        l2Cache.set(key, value, expireSeconds);
    }

    @Override
    public void delete(String key) {
        // 删除两级缓存
        l1Cache.delete(key);
        l2Cache.delete(key);
    }

    @Override
    public void deleteByPrefix(String prefix) {
        l1Cache.deleteByPrefix(prefix);
        l2Cache.deleteByPrefix(prefix);
    }

    @Override
    public boolean hasKey(String key) {
        return l1Cache.hasKey(key) || l2Cache.hasKey(key);
    }

    @Override
    public boolean expire(String key, long seconds) {
        // 只设置L2的过期时间
        return l2Cache.expire(key, seconds);
    }
}
