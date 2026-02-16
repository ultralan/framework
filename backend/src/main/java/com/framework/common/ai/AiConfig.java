package com.framework.common.ai;

import com.framework.common.ai.impl.VolcanoAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * AI 服务配置 —— 根据 ai.provider 注入对应策略实现
 */
@EnableAsync
@Configuration
@RequiredArgsConstructor
public class AiConfig {

    private final AiProperties properties;

    @Bean
    public AiService aiService() {
        return switch (properties.getProvider()) {
            case "volcano" -> new VolcanoAiService(properties.getVolcano());
            // 后续扩展: case "openai" -> new OpenAiService(properties.getOpenai());
            default -> throw new IllegalArgumentException("不支持的 AI 供应商: " + properties.getProvider());
        };
    }
}
