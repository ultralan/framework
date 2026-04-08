package com.framework.common.notify;

import com.framework.common.cache.CacheService;
import com.framework.common.exception.ErrorContentFormatter;
import com.framework.common.exception.MarkdownErrorContentFormatter;
import com.framework.common.notify.impl.FeishuNotifyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 通知服务配置 —— 根据 notify.provider 选择实现
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class NotifyConfig {

    private final NotifyProperties properties;
    private final CacheService cacheService;

    @Value("${spring.profiles.active:unknown}")
    private String activeProfile;

    @Bean
    public ErrorContentFormatter errorContentFormatter() {
        return new MarkdownErrorContentFormatter();
    }

    @Bean
    public NotifyService notifyService() {
        String provider = properties.getProvider();

        return switch (provider) {
            case "feishu" -> {
                String url = properties.getFeishu().getWebhookUrl();
                if (url == null || url.isBlank()) {
                    log.warn("飞书 webhookUrl 未配置，通知将不会发送");
                    yield (title, content) -> log.warn("飞书 webhookUrl 未配置，跳过通知: {}", title);
                }
                yield new FeishuNotifyService(url, cacheService, activeProfile);
            }
            default -> throw new IllegalArgumentException("不支持的通知渠道: " + provider);
        };
    }
}
