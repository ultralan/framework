package com.framework.common.oss;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.oss.impl.S3OssService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OSS 服务配置 —— 优先从数据库加载，无记录时 fallback YAML；配置不完整则注入空实现，不阻塞启动
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class OssConfig {

    private final OssProperties properties;
    private final OssConfigMapper ossConfigMapper;

    @Bean
    public OssService ossService() {
        OssConfigEntity dbConfig = ossConfigMapper.selectOne(
                new LambdaQueryWrapper<OssConfigEntity>().eq(OssConfigEntity::getEnabled, 1));

        String provider;
        if (dbConfig != null) {
            provider = dbConfig.getProvider();
            log.info("OSS 配置来源: 数据库 (provider={})", provider);
        } else {
            provider = properties.getProvider();
            log.info("OSS 配置来源: YAML (provider={})", provider);
        }

        return switch (provider) {
            case "s3" -> {
                OssProperties.S3 s3 = new OssProperties.S3();
                if (dbConfig != null) {
                    s3.setEndpoint(dbConfig.getEndpoint());
                    s3.setRegion(dbConfig.getRegion());
                    s3.setAccessKey(dbConfig.getAccessKey());
                    s3.setSecretKey(dbConfig.getSecretKey());
                    s3.setBucket(dbConfig.getBucket());
                }
                if (s3.getRegion() == null) s3.setRegion(properties.getS3().getRegion());
                if (s3.getEndpoint() == null) s3.setEndpoint(properties.getS3().getEndpoint());
                if (s3.getAccessKey() == null) s3.setAccessKey(properties.getS3().getAccessKey());
                if (s3.getSecretKey() == null) s3.setSecretKey(properties.getS3().getSecretKey());
                if (s3.getBucket() == null) s3.setBucket(properties.getS3().getBucket());

                if (isBlank(s3.getAccessKey()) || isBlank(s3.getSecretKey())) {
                    log.warn("OSS(S3) 配置不完整，已跳过初始化，调用时将抛出异常");
                    yield new UnconfiguredOssService();
                }
                yield new S3OssService(s3);
            }
            default -> throw new IllegalArgumentException("不支持的 OSS 供应商: " + provider);
        };
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
