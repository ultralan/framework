package com.framework.common.notify;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "notify")
public class NotifyProperties {

    /** 当前激活的通知渠道: feishu / dingtalk / wecom / ... */
    private String provider = "feishu";

    private Feishu feishu = new Feishu();

    @Data
    public static class Feishu {
        private String webhookUrl;
    }
}
