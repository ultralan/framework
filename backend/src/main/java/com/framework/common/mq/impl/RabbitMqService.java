package com.framework.common.mq.impl;

import com.framework.common.mq.MqProperties;
import com.framework.common.mq.MqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * RabbitMQ 消息队列实现
 */
@Slf4j
public class RabbitMqService implements MqService {

    private final MqProperties properties;
    private final RabbitTemplate rabbitTemplate;
    private final AmqpAdmin amqpAdmin;
    private final Map<String, Consumer<Object>> subscribers = new ConcurrentHashMap<>();
    private final Map<String, Queue> declaredQueues = new ConcurrentHashMap<>();
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    public RabbitMqService(MqProperties properties, RabbitTemplate rabbitTemplate, AmqpAdmin amqpAdmin) {
        this.properties = properties;
        this.rabbitTemplate = rabbitTemplate;
        this.amqpAdmin = amqpAdmin;
    }

    @Override
    public void send(String topic, Object message) {
        if (shutdown.get()) {
            throw new IllegalStateException("消息队列已关闭");
        }
        if (message == null) {
            return;
        }

        try {
            String exchange = properties.getRabbitmq().getDefaultExchange();
            String routingKey = topic;

            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.debug("消息已发送到 RabbitMQ [exchange={}, routingKey={}]: {}", exchange, routingKey, message);
        } catch (AmqpException e) {
            log.error("发送消息到 RabbitMQ 失败 [topic={}]: {}", topic, e.getMessage(), e);
            throw new RuntimeException("消息发送失败", e);
        }
    }

    @Override
    public void send(String topic, Object message, long delaySeconds) {
        if (delaySeconds <= 0) {
            send(topic, message);
            return;
        }

        try {
            String exchange = properties.getRabbitmq().getDefaultExchange();
            String routingKey = topic;

            // 使用 RabbitMQ 延迟消息插件或 TTL + 死信队列
            MessagePostProcessor processor = msg -> {
                msg.getMessageProperties().setExpiration(String.valueOf(delaySeconds * 1000));
                return msg;
            };

            rabbitTemplate.convertAndSend(exchange, routingKey, message, processor);
            log.debug("延迟消息已发送到 RabbitMQ [exchange={}, routingKey={}, delay={}s]: {}",
                    exchange, routingKey, delaySeconds, message);
        } catch (AmqpException e) {
            log.error("发送延迟消息到 RabbitMQ 失败 [topic={}]: {}", topic, e.getMessage(), e);
            throw new RuntimeException("延迟消息发送失败", e);
        }
    }

    @Override
    public void subscribe(String topic, Consumer<Object> handler) {
        if (shutdown.get()) {
            throw new IllegalStateException("消息队列已关闭");
        }

        // 声明队列（如果不存在）
        Queue queue = declaredQueues.computeIfAbsent(topic, t -> {
            Queue q = new Queue(t, true); // 持久化队列
            amqpAdmin.declareQueue(q);

            // 绑定到默认交换机
            String exchange = properties.getRabbitmq().getDefaultExchange();
            try {
                amqpAdmin.declareExchange(new DirectExchange(exchange, true, false));
            } catch (Exception e) {
                // 交换机可能已存在，忽略错误
            }

            Binding binding = BindingBuilder.bind(q).to(new DirectExchange(exchange)).with(t);
            amqpAdmin.declareBinding(binding);

            log.info("RabbitMQ 队列已声明 [queue={}, exchange={}]", t, exchange);
            return q;
        });

        subscribers.put(topic, handler);

        // 注意：实际消费需要配合 @RabbitListener 或 SimpleMessageListenerContainer
        // 这里只是注册订阅关系，真正的消费由 Spring 管理
        log.info("已订阅 RabbitMQ 主题 [{}]", topic);
    }

    @Override
    public void unsubscribe(String topic) {
        subscribers.remove(topic);
        log.info("已取消订阅 RabbitMQ 主题 [{}]", topic);
    }

    @Override
    public boolean hasSubscriber(String topic) {
        return subscribers.containsKey(topic);
    }

    @Override
    public long getPendingCount(String topic) {
        // RabbitMQ 通过管理 API 获取，这里简化处理
        Queue queue = declaredQueues.get(topic);
        if (queue == null) {
            return 0;
        }

        try {
            Properties properties = amqpAdmin.getQueueProperties(topic);
            if (properties != null) {
                Object messageCount = properties.get("QUEUE_MESSAGE_COUNT");
                if (messageCount instanceof Number) {
                    return ((Number) messageCount).longValue();
                }
            }
        } catch (Exception e) {
            log.warn("获取 RabbitMQ 队列 [{}] 积压数量失败: {}", topic, e.getMessage());
        }
        return -1; // 表示未知
    }

    @Override
    public void clear(String topic) {
        try {
            amqpAdmin.purgeQueue(topic);
            log.info("已清空 RabbitMQ 队列 [{}]", topic);
        } catch (Exception e) {
            log.error("清空 RabbitMQ 队列 [{}] 失败: {}", topic, e.getMessage(), e);
        }
    }

    @Override
    public void shutdown() {
        if (!shutdown.compareAndSet(false, true)) {
            return;
        }

        log.info("正在关闭 RabbitMQ 消息队列...");
        subscribers.clear();
        declaredQueues.clear();
        log.info("RabbitMQ 消息队列已关闭");
    }

    /**
     * 获取订阅者（供 RabbitListener 使用）
     */
    public Consumer<Object> getSubscriber(String topic) {
        return subscribers.get(topic);
    }
}
