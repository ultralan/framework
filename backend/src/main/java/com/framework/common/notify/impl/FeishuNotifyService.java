package com.framework.common.notify.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.framework.common.notify.NotifyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 飞书自定义机器人 Webhook 通知实现
 */
@Slf4j
@RequiredArgsConstructor
public class FeishuNotifyService implements NotifyService {

    private final String webhookUrl;

    @Override
    public void send(String title, String content) {
        JSONObject card = JSONUtil.createObj()
                .set("header", JSONUtil.createObj()
                        .set("title", JSONUtil.createObj()
                                .set("tag", "plain_text")
                                .set("content", title))
                        .set("template", "blue"))
                .set("elements", JSONUtil.createArray()
                        .put(JSONUtil.createObj()
                                .set("tag", "markdown")
                                .set("content", content)));

        JSONObject body = JSONUtil.createObj()
                .set("msg_type", "interactive")
                .set("card", card);

        try {
            String response = HttpRequest.post(webhookUrl)
                    .header("Content-Type", "application/json")
                    .body(body.toString())
                    .timeout(10000)
                    .execute()
                    .body();

            JSONObject result = JSONUtil.parseObj(response);
            if (result.getInt("code", -1) != 0) {
                log.error("飞书通知发送失败: {}", response);
            } else {
                log.info("飞书通知发送成功: {}", title);
            }
        } catch (Exception e) {
            log.error("飞书通知发送异常", e);
        }
    }
}
