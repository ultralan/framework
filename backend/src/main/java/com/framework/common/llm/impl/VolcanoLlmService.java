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
}
