package com.framework.common.cache;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 缓存服务策略接口
 */
public interface CacheService {

    /**
     * 获取缓存
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 获取缓存，不存在则加载
     */
    <T> T get(String key, Class<T> clazz, Supplier<T> loader);

    /**
     * 获取缓存，不存在则加载（带过期时间）
     */
    <T> T get(String key, Class<T> clazz, Supplier<T> loader, long expireSeconds);

    /**
     * 设置缓存
     */
    void set(String key, Object value);

    /**
     * 设置缓存（带过期时间）
     */
    void set(String key, Object value, long expireSeconds);

    /**
     * 删除缓存
     */
    void delete(String key);

    /**
     * 批量删除（按前缀）
     */
    void deleteByPrefix(String prefix);

    /**
     * 判断key是否存在
     */
    boolean hasKey(String key);

    /**
     * 设置过期时间
     */
    boolean expire(String key, long seconds);
}
