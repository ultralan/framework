package com.framework.common.notify;

/**
 * 通知服务策略接口，底层可对接不同通知渠道（飞书 / 钉钉 / 企微 / 邮件 …）
 */
public interface NotifyService {

    void send(String title, String content);

    /**
     * 幂等发送，相同 dedupKey 在窗口期内只发一次
     */
    default void send(String title, String content, String dedupKey, int dedupWindowSeconds) {
        send(title, content);
    }
}
