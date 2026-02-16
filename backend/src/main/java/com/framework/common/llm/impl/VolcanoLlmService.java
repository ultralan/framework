package com.framework.common.llm.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.framework.common.llm.LlmMessage;
import com.framework.common.llm.LlmProperties;
import com.framework.common.llm.LlmService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 火山引擎（豆包）LLM 实现
 */
@Slf4j
@RequiredArgsConstructor
public class VolcanoLlmService implements LlmService {

    private final LlmProperties.Volcano config;

    @Override
    public String chat(String systemPrompt, String userMessage) {
        return chat(List.of(LlmMessage.system(systemPrompt), LlmMessage.user(userMessage)));
    }

    @Override
    public String chat(List<LlmMessage> messages) {
        JSONObject body = new JSONObject();
        body.set("model", config.getModel());

        JSONArray msgArray = new JSONArray();
        for (LlmMessage msg : messages) {
            msgArray.add(new JSONObject().set("role", msg.getRole()).set("content", msg.getContent()));
        }
        body.set("messages", msgArray);

        try {
            String response = HttpRequest.post(config.getApiUrl())
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .timeout(30000)
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            return json.getByPath("choices[0].message.content", String.class);
        } catch (Exception e) {
            log.error("火山 LLM 调用失败", e);
            return null;
        }
    }

    @Override
    public String getProviderName() {
        return "火山引擎（豆包）";
    }

    @Override
    public String getBalance() {
        // 通过一次轻量调用验证 API 可用性并获取 usage 信息
        JSONObject body = new JSONObject();
        body.set("model", config.getModel());
        body.set("max_tokens", 1);
        body.set("messages", JSONUtil.createArray()
                .put(new JSONObject().set("role", "user").set("content", "hi")));

        String time = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder sb = new StringBuilder();
        sb.append("**供应商:** 火山引擎（豆包）\n");
        sb.append("**模型:** ").append(config.getModel()).append("\n");
        sb.append("**查询时间:** ").append(time).append("\n");

        try {
            String baseUrl = config.getApiUrl().replace("/chat/completions", "");
            String response = HttpRequest.post(baseUrl + "/chat/completions")
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .timeout(15000)
                    .execute()
                    .body();

            JSONObject json = JSONUtil.parseObj(response);
            JSONObject usage = json.getJSONObject("usage");
            if (usage != null) {
                sb.append("**状态:** ✅ API 可用\n");
                sb.append("**本次探测 Token:** prompt=")
                        .append(usage.getInt("prompt_tokens", 0))
                        .append(", completion=")
                        .append(usage.getInt("completion_tokens", 0));
            } else if (json.containsKey("error")) {
                sb.append("**状态:** ❌ ").append(json.getByPath("error.message", String.class));
            } else {
                sb.append("**状态:** ⚠️ 响应异常\n").append(response);
            }
        } catch (Exception e) {
            sb.append("**状态:** ❌ 连接失败: ").append(e.getMessage());
        }
        return sb.toString();
    }
}
