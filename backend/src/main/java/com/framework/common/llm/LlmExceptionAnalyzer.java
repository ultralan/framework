package com.framework.common.llm;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.CompletableFuture;

/**
 * LLM 异常分析器
 * 支持同步/异步分析异常堆栈
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class LlmExceptionAnalyzer {

    private final LlmService llmService;

    private static final String SYSTEM_PROMPT =
            "你是一个 Java 后端异常分析助手。请根据异常堆栈简要分析：1) 根因 2) 修复建议。用中文回答，控制在 200 字以内。";

    /**
     * 异步分析异常（结果仅写入日志）
     */
    public void analyzeAsync(Exception e) {
        CompletableFuture.runAsync(() -> {
            String result = analyze(e);
            if (result != null) {
                log.error("LLM 异常分析\n{}", result);
            }
        });
    }

    /**
     * 同步分析异常（返回分析结果）
     */
    public String analyze(Exception e) {
        try {
            StringWriter sw = new StringWriter();
            e.printStackTrace(new PrintWriter(sw));
            String stackTrace = sw.toString();
            
            // 截断过长的堆栈，避免 token 浪费
            if (stackTrace.length() > 3000) {
                stackTrace = stackTrace.substring(0, 3000) + "\n... (truncated)";
            }

            return llmService.chat(SYSTEM_PROMPT, stackTrace);
        } catch (Exception ex) {
            log.warn("LLM 异常分析失败: {}", ex.getMessage());
            return null;
        }
    }
}
