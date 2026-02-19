package com.framework.common.config;

import lombok.Data;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

/**
 * Redisson 分布式锁配置
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "framework.redisson")
public class RedissonConfig {

    /**
     * 模式：single / cluster / sentinel
     */
    private String mode = "single";

    /**
     * Redis 地址
     * - single: redis://localhost:6379
     * - cluster: redis://node1:6379,redis://node2:6379
     * - sentinel: redis://sentinel1:26379,redis://sentinel2:26379
     */
    private String address = "redis://localhost:6379";

    /**
     * 密码
     */
    private String password;

    /**
     * 数据库索引（仅单节点模式）
     */
    private int database = 0;

    /**
     * 最小空闲连接数
     */
    private int connectionMinimumIdleSize = 10;

    /**
     * 连接池大小
     */
    private int connectionPoolSize = 64;

    /**
     * 连接超时（毫秒）
     */
    private int timeout = 3000;

    /**
     * 锁看门狗超时时间（毫秒）
     * 默认30秒，锁会自动续期直到业务完成
     */
    private long lockWatchdogTimeout = 30000;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.setLockWatchdogTimeout(lockWatchdogTimeout);

        switch (mode.toLowerCase()) {
            case "cluster" -> configureCluster(config);
            case "sentinel" -> configureSentinel(config);
            default -> configureSingle(config);
        }

        return Redisson.create(config);
    }

    private void configureSingle(Config config) {
        org.redisson.config.SingleServerConfig singleConfig = config.useSingleServer()
                .setAddress(address)
                .setDatabase(database)
                .setConnectionMinimumIdleSize(connectionMinimumIdleSize)
                .setConnectionPoolSize(connectionPoolSize)
                .setTimeout(timeout);

        if (StringUtils.hasText(password)) {
            singleConfig.setPassword(password);
        }
    }

    private void configureCluster(Config config) {
        org.redisson.config.ClusterServersConfig clusterConfig = config.useClusterServers()
                .addNodeAddress(address.split(","))
                .setMasterConnectionMinimumIdleSize(connectionMinimumIdleSize)
                .setMasterConnectionPoolSize(connectionPoolSize)
                .setTimeout(timeout);

        if (StringUtils.hasText(password)) {
            clusterConfig.setPassword(password);
        }
    }

    private void configureSentinel(Config config) {
        org.redisson.config.SentinelServersConfig sentinelConfig = config.useSentinelServers()
                .addSentinelAddress(address.split(","))
                .setDatabase(database)
                .setMasterConnectionMinimumIdleSize(connectionMinimumIdleSize)
                .setMasterConnectionPoolSize(connectionPoolSize)
                .setTimeout(timeout);

        if (StringUtils.hasText(password)) {
            sentinelConfig.setPassword(password);
        }
    }
}
