package com.framework.common.operationlog;

import com.framework.common.mq.MqService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

/**
 * 操作日志 MQ 配置
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class OperationLogMqConfig implements CommandLineRunner {

    private final MqService mqService;
    private final OperationLogConsumer operationLogConsumer;

    private static final String OPERATION_LOG_TOPIC = "operation:log";

    @Override
    public void run(String... args) {
        // 订阅操作日志主题
        mqService.subscribe(OPERATION_LOG_TOPIC, msg -> {
            if (msg instanceof OperationLogDTO dto) {
                operationLogConsumer.receive(dto);
            } else {
                log.warn("收到未知类型的操作日志消息: {}", msg.getClass());
            }
        });
        log.info("已订阅操作日志主题 [{}]", OPERATION_LOG_TOPIC);
    }
}

