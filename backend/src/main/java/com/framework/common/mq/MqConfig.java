package com.framework.common.mq;

import com.framework.common.mq.impl.DisruptorMqService;
import com.framework.common.mq.impl.RabbitMqService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 消息队列策略配置
 */
@Slf4j
@Configuration
@EnableConfigurationProperties(MqProperties.class)
public class MqConfig {

    /**
     * 根据配置选择消息队列实现
     */
    @Bean(destroyMethod = "shutdown")
    public MqService mqService(MqProperties mqProperties,
            ObjectProvider<RabbitTemplate> rabbitTemplateProvider,
            ObjectProvider<AmqpAdmin> amqpAdminProvider) {
        MqProperties.MqType type = mqProperties.getType();

        return switch (type) {
            case DISRUPTOR -> {
                DisruptorMqService service = new DisruptorMqService(mqProperties);
                yield service;
            }
            case RABBITMQ -> {
                RabbitTemplate rabbitTemplate = rabbitTemplateProvider.getIfAvailable();
                AmqpAdmin amqpAdmin = amqpAdminProvider.getIfAvailable();
                if (rabbitTemplate == null || amqpAdmin == null) {
                    throw new IllegalStateException("消息队列策略配置为 RABBITMQ，但 RabbitMQ 不可用，请检查配置或切换策略");
                }
                if (!isRabbitMqAvailable(rabbitTemplate)) {
                    throw new IllegalStateException("消息队列策略配置为 RABBITMQ，但无法连接到 RabbitMQ 服务");
                }
                RabbitMqService service = new RabbitMqService(mqProperties, rabbitTemplate, amqpAdmin);
                log.info("消息队列策略: RABBITMQ (分布式队列)");
                yield service;
            }
        };
    }

    /**
     * 检测 RabbitMQ 是否可用
     */
    private boolean isRabbitMqAvailable(RabbitTemplate rabbitTemplate) {
        try {
            rabbitTemplate.execute(channel -> {
                channel.queueDeclarePassive("amq.direct");
                return true;
            });
            return true;
        } catch (Exception e) {
            log.warn("RabbitMQ 连接检测失败: {}", e.getMessage());
            return false;
        }
    }
}
