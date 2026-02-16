package com.framework.common.mq;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

/**
 * 消息队列配置属性
 */
@Data
@ConfigurationProperties(prefix = "framework.mq")
public class MqProperties {

    /**
     * 消息队列类型：disruptor / rabbitmq
     */
    private MqType type = MqType.DISRUPTOR;

    /**
     * 默认消费者线程数
     */
    private int consumerThreads = 2;

    /**
     * Disruptor 本地队列配置
     */
    private DisruptorProperties disruptor = new DisruptorProperties();

    /**
     * RabbitMQ 配置（复用 spring.rabbitmq）
     */
    private RabbitmqProperties rabbitmq = new RabbitmqProperties();

    @Data
    public static class DisruptorProperties {
        /**
         * 环形缓冲区大小（必须是2的幂）
         */
        private int bufferSize = 1024;

        /**
         * 生产者类型：SINGLE-单生产者, MULTI-多生产者
         */
        private ProducerType producerType = ProducerType.MULTI;

        /**
         * 等待策略：
         * - BLOCKING: 阻塞等待，CPU占用低，延迟稍高
         * - BUSY_SPIN: 忙等待，CPU占用高，延迟极低
         * - YIELDING: 自旋+yield，平衡模式
         * - SLEEPING: 自旋+休眠，适合异步日志
         */
        private WaitStrategy waitStrategy = WaitStrategy.BLOCKING;

        /**
         * 消费者异常处理：CONTINUE-继续, TERMINATE-终止, RETRY-重试
         */
        private ExceptionHandler exceptionHandler = ExceptionHandler.CONTINUE;

        /**
         * 优雅关闭超时时间
         */
        private Duration shutdownTimeout = Duration.ofSeconds(30);
    }

    @Data
    public static class RabbitmqProperties {
        /**
         * 是否启用（复用 spring.rabbitmq 配置，这里只做开关）
         */
        private boolean enabled = false;

        /**
         * 默认交换机名称
         */
        private String defaultExchange = "framework.direct";

        /**
         * 消息确认模式：NONE-不确认, AUTO-自动确认, MANUAL-手动确认
         */
        private AckMode ackMode = AckMode.AUTO;
    }

    public enum MqType {
        DISRUPTOR,
        RABBITMQ
    }

    public enum ProducerType {
        SINGLE,
        MULTI
    }

    public enum WaitStrategy {
        BLOCKING,
        BUSY_SPIN,
        YIELDING,
        SLEEPING
    }

    public enum ExceptionHandler {
        CONTINUE,
        TERMINATE,
        RETRY
    }

    public enum AckMode {
        NONE,
        AUTO,
        MANUAL
    }
}
