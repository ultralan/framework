package com.framework.common.operationlog;

import cn.hutool.core.bean.BeanUtil;
import com.framework.module.system.entity.SysOperationLog;
import com.framework.module.system.service.SysOperationLogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * 操作日志 MQ 消费者
 * <p>
 * 使用内存队列批量写入数据库，减少数据库压力
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OperationLogConsumer implements CommandLineRunner {

    private final SysOperationLogService operationLogService;

    /**
     * 批量处理队列
     */
    private final BlockingQueue<SysOperationLog> logQueue = new ArrayBlockingQueue<>(10000);

    /**
     * 批量处理大小
     */
    private static final int BATCH_SIZE = 100;

    /**
     * 批量处理间隔(ms)
     */
    private static final long BATCH_INTERVAL = 5000;

    private volatile boolean running = true;

    @Override
    public void run(String... args) {
        // 启动批量消费线程
        Thread consumerThread = new Thread(this::batchConsume, "operation-log-consumer");
        consumerThread.setDaemon(true);
        consumerThread.start();
        log.info("操作日志消费者已启动");
    }

    /**
     * 接收日志消息（由 MQ 调用）
     */
    public void receive(OperationLogDTO dto) {
        if (dto == null) {
            return;
        }

        try {
            SysOperationLog entity = new SysOperationLog();
            BeanUtil.copyProperties(dto, entity);

            // 非阻塞方式放入队列
            if (!logQueue.offer(entity, 100, TimeUnit.MILLISECONDS)) {
                log.warn("操作日志队列已满，丢弃日志: {}", dto.getDescription());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("接收操作日志被中断");
        }
    }

    /**
     * 批量消费日志
     */
    private void batchConsume() {
        while (running) {
            try {
                // 等待并批量获取日志
                java.util.List<SysOperationLog> batch = new java.util.ArrayList<>();

                // 阻塞等待第一条消息
                SysOperationLog first = logQueue.poll(BATCH_INTERVAL, TimeUnit.MILLISECONDS);
                if (first != null) {
                    batch.add(first);
                }

                // 继续获取后续消息，直到达到批量大小或队列为空
                while (batch.size() < BATCH_SIZE) {
                    SysOperationLog log = logQueue.poll(10, TimeUnit.MILLISECONDS);
                    if (log == null) {
                        break;
                    }
                    batch.add(log);
                }

                // 批量保存
                if (!batch.isEmpty()) {
                    saveBatch(batch);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.info("操作日志消费线程被中断");
                break;
            } catch (Exception e) {
                log.error("批量保存操作日志失败: {}", e.getMessage(), e);
            }
        }
    }

    /**
     * 批量保存
     */
    private void saveBatch(java.util.List<SysOperationLog> batch) {
        try {
            // 使用 MyBatis-Plus 的批量保存
            operationLogService.saveBatch(batch);
            log.debug("批量保存操作日志 {} 条", batch.size());
        } catch (Exception e) {
            log.error("批量保存操作日志失败: {}", e.getMessage(), e);
            // 失败时尝试单条保存
            for (SysOperationLog operationLog : batch) {
                try {
                    operationLogService.save(operationLog);
                } catch (Exception ex) {
                    log.error("单条保存操作日志失败: {}", ex.getMessage());
                }
            }
        }
    }

    /**
     * 应用关闭时处理剩余日志
     */
    public void shutdown() {
        running = false;
        log.info("正在处理剩余操作日志...");

        // 处理队列中剩余的日志
        java.util.List<SysOperationLog> remaining = new java.util.ArrayList<>();
        logQueue.drainTo(remaining);
        if (!remaining.isEmpty()) {
            saveBatch(remaining);
        }
        log.info("操作日志消费者已关闭，剩余 {} 条日志已处理", remaining.size());
    }
}
