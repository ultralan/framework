package com.framework.common.llm.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.framework.common.llm.LlmMessage;
import com.framework.common.llm.LlmProperties;
import com.framework.common.llm.LlmService;
import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * DeepSeek LLM 实现 —— 通过 OpenAI Java SDK 接入
 */
@Slf4j
public class DeepSeekLlmService implements LlmService {

    private final LlmProperties.DeepSeek config;
    private final OpenAIClient client;

    public DeepSeekLlmService(LlmProperties.DeepSeek config) {
        this.config = config;
        this.client = OpenAIOkHttpClient.builder()
                .baseUrl(config.getBaseUrl())
                .apiKey(config.getApiKey())
                .build();
    }

    @Override
    public String chat(String systemPrompt, String userMessage) {
        return chat(List.of(LlmMessage.system(systemPrompt), LlmMessage.user(userMessage)));
    }

    @Override
    public String chat(List<LlmMessage> messages) {
        try {
            ChatCompletionCreateParams.Builder builder = ChatCompletionCreateParams.builder()
                    .model(config.getModel());

            for (LlmMessage msg : messages) {
                switch (msg.getRole()) {
                    case "system" -> builder.addSystemMessage(msg.getContent());
                    case "user" -> builder.addUserMessage(msg.getContent());
                    case "assistant" -> builder.addAssistantMessage(msg.getContent());
                }
            }

            ChatCompletion completion = client.chat().completions().create(builder.build());
            return completion.choices().stream()
                    .findFirst()
                    .flatMap(c -> c.message().content())
                    .orElse(null);
        } catch (Exception e) {
            log.error("DeepSeek LLM 调用失败", e);
            return null;
        }
    }

    @Override
    public String getProviderName() {
        return "DeepSeek";
    }

    @Override
    public String getBalance() {
        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("**供应商:** DeepSeek\n");
        sb.append("**模型:** ").append(config.getModel()).append("\n");
        sb.append("**查询时间:** ").append(time).append("\n");

        try {
            String response = HttpRequest.get(config.getBaseUrl() + "/user/balance")
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .timeout(15000)
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            boolean available = json.getBool("is_available", false);
            sb.append("**状态:** ").append(available ? "✅ 可用" : "❌ 不可用").append("\n");

            var balanceInfos = json.getJSONArray("balance_infos");
            if (balanceInfos != null && !balanceInfos.isEmpty()) {
                JSONObject info = balanceInfos.getJSONObject(0);
                sb.append("**总余额:** ").append(info.getStr("total_balance")).append(" ").append(info.getStr("currency")).append("\n");
                sb.append("**充值余额:** ").append(info.getStr("topped_up_balance")).append("\n");
                sb.append("**赠送余额:** ").append(info.getStr("granted_balance"));
            }
        } catch (Exception e) {
            sb.append("**状态:** ❌ 查询失败: ").append(e.getMessage());
        }
        return sb.toString();
    }
}
