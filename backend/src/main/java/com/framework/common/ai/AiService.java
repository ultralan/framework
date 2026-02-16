package com.framework.common.ai;

import java.util.List;

/**
 * AI 服务策略接口，底层可对接不同 LLM 供应商
 */
public interface AiService {

    /**
     * 单轮对话
     */
    String chat(String systemPrompt, String userMessage);

    /**
     * 多轮对话
     */
    String chat(List<AiMessage> messages);
}
