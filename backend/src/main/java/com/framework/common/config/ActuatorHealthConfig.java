package com.framework.common.config;

import com.framework.common.cache.CacheProperties;
import com.framework.common.mq.MqProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.actuate.autoconfigure.health.ConditionalOnEnabledHealthIndicator;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * Actuator 健康检查动态配置
 * 根据缓存策略决定是否启用 Redis 健康检查
 * 根据 MQ 策略决定是否启用 RabbitMQ 健康检查
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class ActuatorHealthConfig {

    private final CacheProperties cacheProperties;
    private final MqProperties mqProperties;

    /**
     * 仅在缓存策略使用 Redis 时启用 Redis 健康检查
     */
    @Bean
    @ConditionalOnEnabledHealthIndicator("redis")
    public HealthIndicator redisHealthIndicator(StringRedisTemplate redisTemplate) {
        CacheProperties.CacheType type = cacheProperties.getType();

        // caffeine 模式不检查 Redis
        if (type == CacheProperties.CacheType.CAFFEINE) {
            return () -> Health.up()
                    .withDetail("status", "DISABLED")
                    .withDetail("reason", "当前使用 CAFFEINE 缓存，不依赖 Redis")
                    .build();
        }

        // redis / composite 模式检查 Redis
        return () -> {
            try {
                redisTemplate.getConnectionFactory().getConnection().ping();
                return Health.up().build();
            } catch (Exception e) {
                return Health.down()
                        .withException(e)
                        .build();
            }
        };
    }

    /**
     * 仅在 MQ 策略使用 RabbitMQ 时启用 RabbitMQ 健康检查
     */
    @Bean
    @ConditionalOnEnabledHealthIndicator("rabbit")
    public HealthIndicator rabbitHealthIndicator(RabbitTemplate rabbitTemplate) {
        MqProperties.MqType type = mqProperties.getType();

        // disruptor 模式不检查 RabbitMQ
        if (type == MqProperties.MqType.DISRUPTOR) {
            return () -> Health.up()
                    .withDetail("status", "DISABLED")
                    .withDetail("reason", "当前使用 DISRUPTOR 本地队列，不依赖 RabbitMQ")
                    .build();
        }

        // rabbitmq 模式检查 RabbitMQ
        return () -> {
            try {
                rabbitTemplate.execute(channel -> {
                    channel.queueDeclarePassive("amq.direct");
                    return true;
                });
                return Health.up().build();
            } catch (Exception e) {
                return Health.down()
                        .withException(e)
                        .build();
            }
        };
    }
}
