package com.framework.common.llm;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;

/**
 * 异步调用 LLM 分析异常，结果写入日志
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmExceptionAnalyzer {

    private final LlmService llmService;

    private static final String SYSTEM_PROMPT =
            "你是一个 Java 后端异常分析助手。请根据异常堆栈简要分析：1) 根因 2) 修复建议。用中文回答，控制在 200 字以内。";

    @Async
    public void analyze(Exception e) {
        try {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String stackTrace = sw.toString();
            // 截断过长的堆栈，避免 token 浪费
            if (stackTrace.length() > 3000) {
                stackTrace = stackTrace.substring(0, 3000) + "\n... (truncated)";
            }

            String result = llmService.chat(SYSTEM_PROMPT, stackTrace);
            if (result != null) {
                log.error("LLM 异常分析\n{}", result);
            }
        } catch (Exception ex) {
            log.warn("LLM 异常分析失败: {}", ex.getMessage());
        }
    }
}
