package com.framework.common.operationlog;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.framework.common.mq.MqService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * 操作日志 AOP 拦截器
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final MqService mqService;
    private final SpelExpressionParser spelParser = new SpelExpressionParser();

    private static final String OPERATION_LOG_TOPIC = "operation:log";

    @Around("@annotation(operationLog)")
    public Object around(ProceedingJoinPoint point, OperationLog operationLog) throws Throwable {
        long startTime = System.currentTimeMillis();

        // 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        // 执行目标方法
        Object result = null;
        Exception exception = null;
        try {
            result = point.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            // 异步记录操作日志
            try {
                OperationLogDTO logDTO = buildOperationLog(
                        point, operationLog, request,
                        result, exception,
                        System.currentTimeMillis() - startTime
                );
                mqService.send(OPERATION_LOG_TOPIC, logDTO);
            } catch (Exception e) {
                log.error("发送操作日志到 MQ 失败: {}", e.getMessage());
            }
        }
    }

    /**
     * 构建操作日志对象
     */
    private OperationLogDTO buildOperationLog(ProceedingJoinPoint point, OperationLog operationLog,
            HttpServletRequest request, Object result, Exception exception, long executionTime) {
        OperationLogDTO dto = new OperationLogDTO();

        // 操作人信息
        try {
            if (StpUtil.isLogin()) {
                dto.setUserId(StpUtil.getLoginIdAsLong());
                dto.setUsername((String) StpUtil.getExtra("username"));
            }
        } catch (Exception e) {
            // 未登录状态
        }

        // 操作信息
        dto.setModule(operationLog.module());
        dto.setType(operationLog.type().name());
        dto.setDescription(parseDescription(operationLog.desc(), point));

        // 请求信息
        if (request != null) {
            dto.setRequestMethod(request.getMethod());
            dto.setRequestUrl(request.getRequestURI());
            dto.setIp(getClientIp(request));
            dto.setUserAgent(request.getHeader("User-Agent"));
        }

        // 请求参数
        if (operationLog.recordParam()) {
            dto.setRequestParam(getRequestParam(point, operationLog.sensitiveFields()));
        }

        // 响应结果
        if (operationLog.recordResult() && result != null) {
            dto.setResponseResult(StrUtil.sub(JSONUtil.toJsonStr(result), 0, 2000));
        }

        // 执行结果
        dto.setExecutionTime(executionTime);
        if (exception != null) {
            dto.setStatus(1);
            dto.setErrorMsg(StrUtil.sub(exception.getMessage(), 0, 500));
        } else {
            dto.setStatus(0);
        }

        dto.setOperationTime(LocalDateTime.now());

        return dto;
    }

    /**
     * 解析 SpEL 表达式描述
     */
    private String parseDescription(String desc, ProceedingJoinPoint point) {
        if (StrUtil.isBlank(desc)) {
            return "";
        }

        // 如果不是 SpEL 表达式，直接返回
        if (!desc.contains("#")) {
            return desc;
        }

        try {
            MethodSignature signature = (MethodSignature) point.getSignature();
            EvaluationContext context = new StandardEvaluationContext();

            // 设置参数
            String[] paramNames = signature.getParameterNames();
            Object[] args = point.getArgs();
            if (paramNames != null) {
                for (int i = 0; i < paramNames.length; i++) {
                    context.setVariable(paramNames[i], args[i]);
                }
            }

            // 设置返回值（这里拿不到，跳过）
            // 设置当前登录用户
            try {
                context.setVariable("userId", StpUtil.getLoginIdAsLong());
            } catch (Exception e) {
                context.setVariable("userId", null);
            }

            return spelParser.parseExpression(desc).getValue(context, String.class);
        } catch (Exception e) {
            log.warn("解析操作日志描述失败: {}", e.getMessage());
            return desc;
        }
    }

    /**
     * 获取请求参数（脱敏处理）
     */
    private String getRequestParam(ProceedingJoinPoint point, String[] sensitiveFields) {
        try {
            Object[] args = point.getArgs();
            if (args == null || args.length == 0) {
                return "";
            }

            Set<String> sensitiveSet = new HashSet<>(Arrays.asList(sensitiveFields));

            // 过滤掉 HttpServletRequest 等不可序列化的对象
            Object[] filteredArgs = Arrays.stream(args)
                    .filter(arg -> !(arg instanceof HttpServletRequest))
                    .toArray();

            String json = JSONUtil.toJsonStr(filteredArgs);

            // 简单脱敏处理（实际项目中可以使用更完善的脱敏工具）
            for (String field : sensitiveSet) {
                json = json.replaceAll("\"" + field + "\":\"[^\"]*\"", "\"" + field + "\":\"******\"");
                json = json.replaceAll("\"" + field + "\":\\s*\"[^\"]*\"", "\"" + field + "\": \"******\"");
            }

            return StrUtil.sub(json, 0, 2000);
        } catch (Exception e) {
            return "参数序列化失败: " + e.getMessage();
        }
    }

    /**
     * 获取客户端 IP
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StrUtil.isBlank(ip) || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 多个代理情况，取第一个 IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
