package com.framework.common.cache;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 缓存配置属性
 */
@Data
@ConfigurationProperties(prefix = "framework.cache")
public class CacheProperties {

    /**
     * 缓存类型：redis / caffeine / composite
     */
    private CacheType type = CacheType.REDIS;

    /**
     * 默认过期时间（秒）
     */
    private long defaultExpireSeconds = 3600;

    /**
     * 缓存key前缀
     */
    private String keyPrefix = "framework:";

    /**
     * Caffeine本地缓存配置
     */
    private CaffeineProperties caffeine = new CaffeineProperties();

    /**
     * 二级缓存配置
     */
    private CompositeProperties composite = new CompositeProperties();

    @Data
    public static class CaffeineProperties {
        /**
         * 最大容量
         */
        private long maximumSize = 10000;

        /**
         * 写入后过期时间
         */
        private Duration expireAfterWrite = Duration.ofMinutes(10);
    }

    @Data
    public static class CompositeProperties {
        /**
         * 一级缓存（本地）类型
         */
        private CacheType l1Type = CacheType.CAFFEINE;

        /**
         * 二级缓存（远程）类型
         */
        private CacheType l2Type = CacheType.REDIS;

        /**
         * 一级缓存过期时间（秒）- 应短于二级缓存
         */
        private long l1ExpireSeconds = 60;

        /**
         * 二级缓存过期时间（秒）
         */
        private long l2ExpireSeconds = 3600;
    }

    public enum CacheType {
        REDIS,
        CAFFEINE,
        COMPOSITE
    }
}
