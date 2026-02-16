package com.framework.common.llm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.llm.impl.VolcanoLlmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * LLM 服务配置 —— 优先从数据库加载，无记录时 fallback YAML
 */
@Slf4j
@EnableAsync
@Configuration
@RequiredArgsConstructor
public class LlmConfig {

    private final LlmProperties properties;
    private final LlmConfigMapper llmConfigMapper;

    @Bean
    public LlmService llmService() {
        LlmConfigEntity dbConfig = llmConfigMapper.selectOne(
                new LambdaQueryWrapper<LlmConfigEntity>().eq(LlmConfigEntity::getEnabled, 1));

        String provider;
        if (dbConfig != null) {
            provider = dbConfig.getProvider();
            log.info("LLM 配置来源: 数据库 (provider={})", provider);
        } else {
            provider = properties.getProvider();
            log.info("LLM 配置来源: YAML (provider={})", provider);
        }

        return switch (provider) {
            case "volcano" -> {
                LlmProperties.Volcano volcano = new LlmProperties.Volcano();
                if (dbConfig != null) {
                    volcano.setApiUrl(dbConfig.getApiUrl());
                    volcano.setApiKey(dbConfig.getApiKey());
                    volcano.setModel(dbConfig.getModel());
                }
                // DB 字段为空时 fallback YAML 默认值
                if (volcano.getApiUrl() == null) volcano.setApiUrl(properties.getVolcano().getApiUrl());
                if (volcano.getApiKey() == null) volcano.setApiKey(properties.getVolcano().getApiKey());
                if (volcano.getModel() == null) volcano.setModel(properties.getVolcano().getModel());
                yield new VolcanoLlmService(volcano);
            }
            default -> throw new IllegalArgumentException("不支持的 LLM 供应商: " + provider);
        };
    }
}
