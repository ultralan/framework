package com.framework.common.mq.impl;

import com.framework.common.mq.MqProperties;
import com.framework.common.mq.MqService;
import com.lmax.disruptor.*;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

/**
 * Disruptor 本地消息队列实现
 */
@Slf4j
public class DisruptorMqService implements MqService {

    private final MqProperties properties;
    private final Map<String, TopicDisruptor> topicDisruptors = new ConcurrentHashMap<>();
    private final Map<String, Consumer<Object>> subscribers = new ConcurrentHashMap<>();
    private final ScheduledExecutorService delayExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "mq-delay-scheduler");
        t.setDaemon(true);
        return t;
    });
    private final AtomicBoolean shutdown = new AtomicBoolean(false);

    public DisruptorMqService(MqProperties properties) {
        this.properties = properties;
    }

    @Override
    public void send(String topic, Object message) {
        if (shutdown.get()) {
            throw new IllegalStateException("消息队列已关闭");
        }
        if (message == null) {
            return;
        }

        TopicDisruptor disruptor = getOrCreateDisruptor(topic);
        RingBuffer<MessageEvent> ringBuffer = disruptor.getRingBuffer();

        boolean published = ringBuffer.tryPublishEvent((event, sequence, msg) -> event.setData(msg), message);
        if (!published) {
            log.warn("主题 [{}] 队列已满，消息发送失败", topic);
            throw new RuntimeException("队列已满，请稍后重试");
        }
        log.debug("消息已发送到主题 [{}]: {}", topic, message);
    }

    @Override
    public void send(String topic, Object message, long delaySeconds) {
        if (delaySeconds <= 0) {
            send(topic, message);
            return;
        }

        delayExecutor.schedule(() -> send(topic, message), delaySeconds, TimeUnit.SECONDS);
        log.debug("延迟消息已调度，主题 [{}], 延迟 {} 秒", topic, delaySeconds);
    }

    @Override
    public void subscribe(String topic, Consumer<Object> handler) {
        if (shutdown.get()) {
            throw new IllegalStateException("消息队列已关闭");
        }

        subscribers.put(topic, handler);

        // 如果该主题的 Disruptor 已存在，需要重建以应用新的 handler
        TopicDisruptor existing = topicDisruptors.remove(topic);
        if (existing != null) {
            existing.shutdown();
        }

        // 创建新的 Disruptor
        getOrCreateDisruptor(topic);
        log.info("已订阅主题 [{}]", topic);
    }

    @Override
    public void unsubscribe(String topic) {
        subscribers.remove(topic);
        TopicDisruptor disruptor = topicDisruptors.remove(topic);
        if (disruptor != null) {
            disruptor.shutdown();
        }
        log.info("已取消订阅主题 [{}]", topic);
    }

    @Override
    public boolean hasSubscriber(String topic) {
        return subscribers.containsKey(topic);
    }

    @Override
    public long getPendingCount(String topic) {
        TopicDisruptor disruptor = topicDisruptors.get(topic);
        if (disruptor == null) {
            return 0;
        }
        return disruptor.getPendingCount();
    }

    @Override
    public void clear(String topic) {
        TopicDisruptor disruptor = topicDisruptors.remove(topic);
        if (disruptor != null) {
            disruptor.shutdown();
            log.info("已清空主题 [{}]", topic);
        }
    }

    @Override
    public void shutdown() {
        if (!shutdown.compareAndSet(false, true)) {
            return;
        }

        log.info("正在关闭 Disruptor 消息队列...");

        // 关闭延迟调度器
        delayExecutor.shutdown();
        try {
            if (!delayExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                delayExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            delayExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        // 关闭所有 Disruptor
        topicDisruptors.forEach((topic, disruptor) -> {
            try {
                disruptor.shutdown();
            } catch (Exception e) {
                log.warn("关闭主题 [{}] 失败: {}", topic, e.getMessage());
            }
        });
        topicDisruptors.clear();
        subscribers.clear();

        log.info("Disruptor 消息队列已关闭");
    }

    /**
     * 获取或创建主题的 Disruptor
     */
    private TopicDisruptor getOrCreateDisruptor(String topic) {
        return topicDisruptors.computeIfAbsent(topic, t -> {
            Consumer<Object> handler = subscribers.get(t);
            if (handler == null) {
                // 没有订阅者时创建一个默认的（丢弃消息）
                handler = msg -> log.warn("主题 [{}] 没有订阅者，消息被丢弃: {}", t, msg);
            }
            return createDisruptor(t, handler);
        });
    }

    /**
     * 创建 Disruptor
     */
    private TopicDisruptor createDisruptor(String topic, Consumer<Object> handler) {
        MqProperties.DisruptorProperties config = properties.getDisruptor();

        // 等待策略
        WaitStrategy waitStrategy = switch (config.getWaitStrategy()) {
            case BUSY_SPIN -> new BusySpinWaitStrategy();
            case YIELDING -> new YieldingWaitStrategy();
            case SLEEPING -> new SleepingWaitStrategy();
            default -> new BlockingWaitStrategy();
        };

        // 生产者类型
        ProducerType producerType = switch (config.getProducerType()) {
            case SINGLE -> ProducerType.SINGLE;
            default -> ProducerType.MULTI;
        };

        // 线程工厂
        ThreadFactory threadFactory = r -> {
            Thread t = new Thread(r, "mq-consumer-" + topic);
            t.setDaemon(true);
            return t;
        };

        // 创建 Disruptor
        Disruptor<MessageEvent> disruptor = new Disruptor<>(
                MessageEvent::new,
                config.getBufferSize(),
                threadFactory,
                producerType,
                waitStrategy
        );

        // 异常处理器
        ExceptionHandler<MessageEvent> exceptionHandler = new ExceptionHandler<>() {
            @Override
            public void handleEventException(Throwable ex, long sequence, MessageEvent event) {
                log.error("处理消息失败 [seq={}, topic={}]: {}", sequence, topic, ex.getMessage(), ex);
                if (config.getExceptionHandler() == MqProperties.ExceptionHandler.TERMINATE) {
                    throw new RuntimeException("消息处理异常，终止消费者", ex);
                }
            }

            @Override
            public void handleOnStartException(Throwable ex) {
                log.error("启动消费者失败 [topic={}]: {}", topic, ex.getMessage(), ex);
            }

            @Override
            public void handleOnShutdownException(Throwable ex) {
                log.error("关闭消费者失败 [topic={}]: {}", topic, ex.getMessage(), ex);
            }
        };
        disruptor.setDefaultExceptionHandler(exceptionHandler);

        // 事件处理器
        EventHandler<MessageEvent> eventHandler = (event, sequence, endOfBatch) -> {
            try {
                handler.accept(event.getData());
            } finally {
                event.clear();
            }
        };

        disruptor.handleEventsWith(eventHandler);
        disruptor.start();

        log.info("Disruptor 已创建 [topic={}, bufferSize={}, producerType={}, waitStrategy={}]",
                topic, config.getBufferSize(), config.getProducerType(), config.getWaitStrategy());

        return new TopicDisruptor(disruptor, config.getBufferSize());
    }

    /**
     * Disruptor 包装类
     */
    private static class TopicDisruptor {
        private final Disruptor<MessageEvent> disruptor;
        private final int bufferSize;

        TopicDisruptor(Disruptor<MessageEvent> disruptor, int bufferSize) {
            this.disruptor = disruptor;
            this.bufferSize = bufferSize;
        }

        RingBuffer<MessageEvent> getRingBuffer() {
            return disruptor.getRingBuffer();
        }

        long getPendingCount() {
            // Disruptor 没有直接提供积压数量，用缓冲区大小减去可用槽位估算
            return bufferSize - (getRingBuffer().getCursor() - getRingBuffer().getMinimumGatingSequence());
        }

        void shutdown() {
            disruptor.shutdown();
        }
    }

    /**
     * 消息事件
     */
    @Data
    public static class MessageEvent {
        private Object data;

        void setData(Object data) {
            this.data = data;
        }

        Object getData() {
            return data;
        }

        void clear() {
            this.data = null;
        }
    }
}
