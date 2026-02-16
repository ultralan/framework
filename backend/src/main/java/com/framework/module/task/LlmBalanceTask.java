package com.framework.module.task;

import com.framework.common.llm.LlmService;
import com.framework.common.notify.NotifyService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 定时推送所有 LLM 供应商余额信息到通知渠道
 */
@Slf4j
@Component
public class LlmBalanceTask {

    @Resource
    private NotifyService notifyService;

    @Resource(name = "allLlmServices")
    private List<LlmService> allLlmServices;

    /**
     * 每天 01:35 执行（可通过 YAML 覆盖 cron 表达式）
     */
    @Scheduled(cron = "${task.llm-balance.cron:0 04 2 * * ?}")
    public void pushLlmBalance() {
        log.info("开始查询所有 LLM 供应商余额...");
        StringBuilder report = new StringBuilder();

        for (LlmService svc : allLlmServices) {
            try {
                report.append(svc.getBalance());
            } catch (Exception e) {
                log.error("{} 余额查询失败", svc.getProviderName(), e);
                report.append("**供应商:** ").append(svc.getProviderName())
                        .append("\n**状态:** ❌ 查询失败: ").append(e.getMessage());
            }
            report.append("\n\n---\n\n");
        }

        try {
            notifyService.send("LLM 余额报告", report.toString().trim());
            log.info("LLM 余额推送完成，共 {} 个供应商", allLlmServices.size());
        } catch (Exception e) {
            log.error("LLM 余额推送失败", e);
        }
    }
}
