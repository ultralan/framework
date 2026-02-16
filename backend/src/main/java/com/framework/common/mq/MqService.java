package com.framework.common.mq;

import java.util.function.Consumer;

/**
 * 消息队列服务策略接口
 */
public interface MqService {

    /**
     * 发送消息到指定主题
     *
     * @param topic   主题/队列名称
     * @param message 消息内容
     */
    void send(String topic, Object message);

    /**
     * 发送消息（带延迟）
     *
     * @param topic        主题/队列名称
     * @param message      消息内容
     * @param delaySeconds 延迟秒数
     */
    void send(String topic, Object message, long delaySeconds);

    /**
     * 订阅消息
     *
     * @param topic    主题/队列名称
     * @param handler  消息处理器
     */
    void subscribe(String topic, Consumer<Object> handler);

    /**
     * 取消订阅
     *
     * @param topic 主题/队列名称
     */
    void unsubscribe(String topic);

    /**
     * 判断主题是否存在订阅者
     *
     * @param topic 主题/队列名称
     * @return true-存在订阅者
     */
    boolean hasSubscriber(String topic);

    /**
     * 获取队列积压消息数量
     *
     * @param topic 主题/队列名称
     * @return 积压数量（本地队列返回近似值）
     */
    long getPendingCount(String topic);

    /**
     * 清空指定主题的消息
     *
     * @param topic 主题/队列名称
     */
    void clear(String topic);

    /**
     * 关闭消息队列服务
     */
    void shutdown();
}
