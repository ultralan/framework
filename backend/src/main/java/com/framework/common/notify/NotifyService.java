package com.framework.common.notify;

/**
 * 通知服务策略接口，底层可对接不同通知渠道（飞书 / 钉钉 / 企微 / 邮件 …）
 */
public interface NotifyService {

    /**
     * 发送通知
     *
     * @param title   标题
     * @param content 内容（支持各渠道的富文本格式，如飞书 Markdown）
     */
    void send(String title, String content);
}
