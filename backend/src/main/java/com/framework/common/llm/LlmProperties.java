package com.framework.common.llm;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "llm")
public class LlmProperties {

    /** 当前激活的供应商: volcano / deepseek / ... */
    private String provider = "volcano";

    private Volcano volcano = new Volcano();
    private DeepSeek deepseek = new DeepSeek();

    @Data
    public static class Volcano {
        private String apiUrl = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";
        private String apiKey;
        private String model = "doubao-1-5-lite-32k-250115";
    }

    @Data
    public static class DeepSeek {
        private String baseUrl = "https://api.deepseek.com";
        private String apiKey;
        private String model = "deepseek-chat";
    }
}
