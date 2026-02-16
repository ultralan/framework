package com.framework.common.llm;

import java.util.List;

/**
 * LLM 服务策略接口，底层可对接不同 LLM 供应商
 */
public interface LlmService {

    /**
     * 单轮对话
     */
    String chat(String systemPrompt, String userMessage);

    /**
     * 多轮对话
     */
    String chat(List<LlmMessage> messages);

    /**
     * 查询余额 / 用量信息，返回格式化文本（供通知推送使用）
     */
    default String getBalance() {
        return "当前 LLM 供应商暂不支持余额查询";
    }

    /**
     * 供应商名称（用于余额报告区分来源）
     */
    default String getProviderName() {
        return "Unknown";
    }
}
