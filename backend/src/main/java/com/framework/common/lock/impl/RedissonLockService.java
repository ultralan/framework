package com.framework.common.lock.impl;

import com.framework.common.lock.LockService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Redisson 分布式锁实现
 * 支持可重入、自动续期（看门狗）
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedissonLockService implements LockService {

    private final RedissonClient redissonClient;

    /**
     * 锁前缀，避免与其他 key 冲突
     */
    private static final String LOCK_PREFIX = "lock:";

    /**
     * 本地锁缓存，用于快速判断当前线程是否持有锁
     * 注意：仅用于同 JVM 内的快速判断，分布式判断仍需通过 Redis
     */
    private final ConcurrentHashMap<String, RLock> localLockCache = new ConcurrentHashMap<>();

    @Override
    public void lock(String key) {
        String lockKey = buildLockKey(key);
        RLock lock = redissonClient.getLock(lockKey);
        lock.lock();
        localLockCache.put(key, lock);
        log.debug("获取锁成功: {}", lockKey);
    }

    @Override
    public boolean tryLock(String key) {
        String lockKey = buildLockKey(key);
        RLock lock = redissonClient.getLock(lockKey);
        boolean success = lock.tryLock();
        if (success) {
            localLockCache.put(key, lock);
            log.debug("尝试获取锁成功: {}", lockKey);
        } else {
            log.debug("尝试获取锁失败: {}", lockKey);
        }
        return success;
    }

    @Override
    public boolean tryLock(String key, long waitTime, TimeUnit timeUnit) {
        String lockKey = buildLockKey(key);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean success = lock.tryLock(waitTime, timeUnit);
            if (success) {
                localLockCache.put(key, lock);
                log.debug("尝试获取锁成功: {}, waitTime={} {}", lockKey, waitTime, timeUnit);
            } else {
                log.debug("尝试获取锁失败: {}, waitTime={} {}", lockKey, waitTime, timeUnit);
            }
            return success;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("获取锁被中断: {}", lockKey);
            return false;
        }
    }

    @Override
    public boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit timeUnit) {
        String lockKey = buildLockKey(key);
        RLock lock = redissonClient.getLock(lockKey);
        try {
            boolean success = lock.tryLock(waitTime, leaseTime, timeUnit);
            if (success) {
                localLockCache.put(key, lock);
                log.debug("尝试获取锁成功: {}, waitTime={} {}, leaseTime={} {}",
                        lockKey, waitTime, timeUnit, leaseTime, timeUnit);
            } else {
                log.debug("尝试获取锁失败: {}, waitTime={} {}", lockKey, waitTime, timeUnit);
            }
            return success;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("获取锁被中断: {}", lockKey);
            return false;
        }
    }

    @Override
    public void unlock(String key) {
        String lockKey = buildLockKey(key);
        RLock lock = localLockCache.get(key);

        if (lock == null) {
            lock = redissonClient.getLock(lockKey);
        }

        try {
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
                localLockCache.remove(key);
                log.debug("释放锁成功: {}", lockKey);
            } else {
                log.warn("当前线程未持有锁，无法释放: {}", lockKey);
            }
        } catch (IllegalMonitorStateException e) {
            log.warn("锁已过期或已被释放: {}", lockKey);
            localLockCache.remove(key);
        }
    }

    @Override
    public boolean isLocked(String key) {
        String lockKey = buildLockKey(key);
        RLock lock = redissonClient.getLock(lockKey);
        return lock.isLocked();
    }

    @Override
    public boolean isHeldByCurrentThread(String key) {
        String lockKey = buildLockKey(key);
        RLock lock = localLockCache.get(key);

        if (lock == null) {
            lock = redissonClient.getLock(lockKey);
        }

        return lock.isHeldByCurrentThread();
    }

    @Override
    public <T> T executeWithLock(String key, Supplier<T> supplier) {
        lock(key);
        try {
            return supplier.get();
        } finally {
            unlock(key);
        }
    }

    @Override
    public <T> T executeWithLock(String key, long waitTime, long leaseTime, TimeUnit timeUnit, Supplier<T> supplier) {
        boolean locked = tryLock(key, waitTime, leaseTime, timeUnit);
        if (!locked) {
            log.warn("获取锁失败，跳过执行: {}", buildLockKey(key));
            return null;
        }
        try {
            return supplier.get();
        } finally {
            unlock(key);
        }
    }

    @Override
    public void executeWithLock(String key, Runnable runnable) {
        lock(key);
        try {
            runnable.run();
        } finally {
            unlock(key);
        }
    }

    /**
     * 构建锁 key
     */
    private String buildLockKey(String key) {
        return LOCK_PREFIX + key;
    }
}
