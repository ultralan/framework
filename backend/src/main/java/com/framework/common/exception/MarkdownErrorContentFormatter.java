package com.framework.common.exception;

import java.time.format.DateTimeFormatter;

/**
 * Markdown 格式（适用于飞书 / 钉钉 / 企微等支持 Markdown 的渠道）
 */
public class MarkdownErrorContentFormatter implements ErrorContentFormatter {

    public static final String STACK_SEPARATOR = "\n<!-- STACK_TRACE -->\n";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public String format(ErrorEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append("**时间**: ").append(event.time().format(FMT)).append("\n\n");

        if (event.method() != null) {
            sb.append("**请求**: ").append(event.method()).append(" ").append(event.uri()).append("\n");
            if (event.queryString() != null) sb.append("**参数**: ").append(event.queryString()).append("\n");
            sb.append("**IP**: ").append(event.remoteAddr()).append("\n\n");
        }

        sb.append("**异常类型**: ").append(event.exceptionClass()).append("\n");
        sb.append("**异常消息**: ").append(event.exceptionMessage()).append("\n\n");

        if (event.aiAnalysis() != null && !event.aiAnalysis().isEmpty()) {
            sb.append("**AI 分析**: \n").append(event.aiAnalysis()).append("\n\n");
        }

        sb.append(STACK_SEPARATOR).append(event.stackTrace());
        return sb.toString();
    }
}
