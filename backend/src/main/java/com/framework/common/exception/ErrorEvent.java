package com.framework.common.exception;

import cn.hutool.crypto.digest.MD5;
import jakarta.servlet.http.HttpServletRequest;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

/**
 * 故障事件数据载体
 */
public record ErrorEvent(
        LocalDateTime time,
        String exceptionClass,
        String exceptionMessage,
        String method,
        String uri,
        String queryString,
        String remoteAddr,
        String aiAnalysis,
        String stackTrace
) {

    public static ErrorEvent of(Throwable e, HttpServletRequest request, String aiAnalysis) {
        String method = null, uri = null, query = null, ip = null;
        if (request != null) {
            method = request.getMethod();
            uri = request.getRequestURI();
            query = request.getQueryString();
            ip = request.getRemoteAddr();
        }
        return new ErrorEvent(
                LocalDateTime.now(),
                e.getClass().getName(),
                e.getMessage(),
                method, uri, query, ip,
                aiAnalysis,
                truncateStack(e, 50)
        );
    }

    public String title() {
        String env = System.getProperty("spring.profiles.active", "unknown");
        String simpleName = exceptionClass.substring(exceptionClass.lastIndexOf('.') + 1);
        return String.format("[%s] 线上故障: %s", env.toUpperCase(), simpleName);
    }

    public String dedupKey() {
        StringBuilder sb = new StringBuilder(exceptionClass);
        if (exceptionMessage != null) {
            sb.append("|").append(exceptionMessage.length() > 50 ? exceptionMessage.substring(0, 50) : exceptionMessage);
        }
        if (method != null) sb.append("|").append(method).append("|").append(uri);
        return "error-notify:" + MD5.create().digestHex(sb.toString());
    }

    private static String truncateStack(Throwable e, int maxLines) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        String[] lines = sw.toString().split("\n");
        if (lines.length <= maxLines) return sw.toString();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < maxLines; i++) sb.append(lines[i]).append("\n");
        sb.append("... (").append(lines.length - maxLines).append(" more lines)");
        return sb.toString();
    }
}
