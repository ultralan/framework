package com.framework.common.notify.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.framework.common.cache.CacheService;
import com.framework.common.exception.MarkdownErrorContentFormatter;
import com.framework.common.notify.NotifyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;

@Slf4j
@RequiredArgsConstructor
public class FeishuNotifyService implements NotifyService {

    private final String webhookUrl;
    private final CacheService cacheService;
    private final String activeProfile;

    @Override
    @Async
    public void send(String title, String content) {
        doSend(title, content);
    }

    @Override
    @Async
    public void send(String title, String content, String dedupKey, int dedupWindowSeconds) {
        if (cacheService.get(dedupKey, String.class) != null) {
            log.debug("通知已发送过，跳过: {}", dedupKey);
            return;
        }
        cacheService.set(dedupKey, "1", dedupWindowSeconds);
        doSend(title, content);
    }

    private JSONArray buildElements(String content) {
        JSONArray elements = JSONUtil.createArray();
        int idx = content.indexOf(MarkdownErrorContentFormatter.STACK_SEPARATOR);
        if (idx < 0) {
            elements.put(JSONUtil.createObj().set("tag", "markdown").set("content", content));
            return elements;
        }
        String main = content.substring(0, idx);
        String stack = content.substring(idx + MarkdownErrorContentFormatter.STACK_SEPARATOR.length());
        elements.put(JSONUtil.createObj().set("tag", "markdown").set("content", main));
        elements.put(JSONUtil.createObj()
                .set("tag", "collapsible_panel")
                .set("expanded", false)
                .set("header", JSONUtil.createObj()
                        .set("title", JSONUtil.createObj()
                                .set("tag", "plain_text")
                                .set("content", "堆栈信息 (点击展开)")))
                .set("elements", JSONUtil.createArray()
                        .put(JSONUtil.createObj()
                                .set("tag", "markdown")
                                .set("content", "```\n" + stack + "\n```"))));
        return elements;
    }

    private void doSend(String title, String content) {
        JSONArray elements = buildElements(content);

        JSONObject card = JSONUtil.createObj()
                .set("header", JSONUtil.createObj()
                        .set("title", JSONUtil.createObj()
                                .set("tag", "plain_text")
                                .set("content", title))
                        .set("template", "dev".equals(activeProfile) ? "yellow" : "red"))
                .set("elements", elements);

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
            }
        } catch (Exception e) {
            log.error("飞书通知发送异常", e);
        }
    }
}
