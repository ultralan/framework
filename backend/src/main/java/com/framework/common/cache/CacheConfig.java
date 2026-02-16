package com.framework.common.cache;

import com.framework.common.cache.impl.CaffeineCacheService;
import com.framework.common.cache.impl.CompositeCacheService;
import com.framework.common.cache.impl.RedisCacheService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * 缓存策略配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(CacheProperties.class)
public class CacheConfig {

    /**
     * 根据配置选择缓存实现
     * 严格模式：配置什么就用什么，Redis不可用时报错而非降级
     */
    @Bean
    public CacheService cacheService(CacheProperties cacheProperties,
            ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        CacheProperties.CacheType type = cacheProperties.getType();

        return switch (type) {
            case REDIS -> {
                StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
                if (redisTemplate == null || !isRedisAvailable(redisTemplate)) {
                    throw new IllegalStateException("缓存策略配置为REDIS，但Redis不可用，请检查Redis配置或切换缓存策略");
                }
                yield new RedisCacheService(redisTemplate, cacheProperties);
            }
            case CAFFEINE -> {
                CaffeineCacheService service = new CaffeineCacheService(cacheProperties);
                service.init();
                yield service;
            }
            case COMPOSITE -> {
                StringRedisTemplate redisTemplate = redisTemplateProvider.getIfAvailable();
                if (redisTemplate == null || !isRedisAvailable(redisTemplate)) {
                    throw new IllegalStateException("缓存策略配置为COMPOSITE，但Redis不可用，请检查Redis配置或切换缓存策略");
                }
                CompositeCacheService service = new CompositeCacheService(cacheProperties, redisTemplate);
                service.init();
                yield service;
            }
        };
    }

    /**
     * 检测Redis是否可用
     */
    private boolean isRedisAvailable(StringRedisTemplate redisTemplate) {
        try {
            redisTemplate.getConnectionFactory().getConnection().ping();
            return true;
        } catch (Exception e) {
            log.warn("Redis连接检测失败: {}", e.getMessage());
            return false;
        }
    }
}
