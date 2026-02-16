package com.framework.common.llm;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.framework.common.llm.impl.DeepSeekLlmService;
import com.framework.common.llm.impl.VolcanoLlmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    /**
     * 主 LLM 服务（用于对话、异常分析等），取 enabled=1 的供应商
     */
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

        return buildService(provider, dbConfig);
    }

    /**
     * 所有已配置的 LLM 服务（用于余额查询等需要遍历全部供应商的场景）
     */
    @Bean("allLlmServices")
    public List<LlmService> allLlmServices() {
        List<LlmService> services = new ArrayList<>();
        Set<String> loadedProviders = new HashSet<>();

        // 1. 从数据库加载所有配置行
        List<LlmConfigEntity> dbConfigs = llmConfigMapper.selectList(null);
        for (LlmConfigEntity db : dbConfigs) {
            try {
                services.add(buildService(db.getProvider(), db));
                loadedProviders.add(db.getProvider());
            } catch (Exception e) {
                log.warn("构建 LLM 服务失败 (provider={}): {}", db.getProvider(), e.getMessage());
            }
        }

        // 2. YAML 中配置了但 DB 中没有的供应商，补充加载
        if (!loadedProviders.contains("volcano") && properties.getVolcano().getApiKey() != null) {
            services.add(buildService("volcano", null));
            loadedProviders.add("volcano");
        }
        if (!loadedProviders.contains("deepseek") && properties.getDeepseek().getApiKey() != null) {
            services.add(buildService("deepseek", null));
            loadedProviders.add("deepseek");
        }

        log.info("已加载 {} 个 LLM 供应商: {}", services.size(), loadedProviders);
        return services;
    }

    private LlmService buildService(String provider, LlmConfigEntity dbConfig) {
        return switch (provider) {
            case "volcano" -> {
                LlmProperties.Volcano v = new LlmProperties.Volcano();
                if (dbConfig != null) {
                    v.setApiUrl(dbConfig.getApiUrl());
                    v.setApiKey(dbConfig.getApiKey());
                    v.setModel(dbConfig.getModel());
                }
                if (v.getApiUrl() == null) v.setApiUrl(properties.getVolcano().getApiUrl());
                if (v.getApiKey() == null) v.setApiKey(properties.getVolcano().getApiKey());
                if (v.getModel() == null) v.setModel(properties.getVolcano().getModel());
                yield new VolcanoLlmService(v);
            }
            case "deepseek" -> {
                LlmProperties.DeepSeek d = new LlmProperties.DeepSeek();
                if (dbConfig != null) {
                    d.setBaseUrl(dbConfig.getApiUrl());
                    d.setApiKey(dbConfig.getApiKey());
                    d.setModel(dbConfig.getModel());
                }
                if (d.getBaseUrl() == null) d.setBaseUrl(properties.getDeepseek().getBaseUrl());
                if (d.getApiKey() == null) d.setApiKey(properties.getDeepseek().getApiKey());
                if (d.getModel() == null) d.setModel(properties.getDeepseek().getModel());
                yield new DeepSeekLlmService(d);
            }
            default -> throw new IllegalArgumentException("不支持的 LLM 供应商: " + provider);
        };
    }
}
