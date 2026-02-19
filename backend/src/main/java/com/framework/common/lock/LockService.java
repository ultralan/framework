package com.framework.common.lock;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * 分布式锁服务接口
 */
public interface LockService {

    /**
     * 获取锁（阻塞式，直到获取成功）
     *
     * @param key 锁标识
     */
    void lock(String key);

    /**
     * 尝试获取锁（非阻塞）
     *
     * @param key 锁标识
     * @return 是否获取成功
     */
    boolean tryLock(String key);

    /**
     * 尝试获取锁（带超时时间）
     *
     * @param key       锁标识
     * @param waitTime  等待时间
     * @param timeUnit  时间单位
     * @return 是否获取成功
     */
    boolean tryLock(String key, long waitTime, TimeUnit timeUnit);

    /**
     * 尝试获取锁（带等待时间和租约时间）
     *
     * @param key       锁标识
     * @param waitTime  等待时间
     * @param leaseTime 租约时间（到期自动释放）
     * @param timeUnit  时间单位
     * @return 是否获取成功
     */
    boolean tryLock(String key, long waitTime, long leaseTime, TimeUnit timeUnit);

    /**
     * 释放锁
     *
     * @param key 锁标识
     */
    void unlock(String key);

    /**
     * 判断是否已加锁
     *
     * @param key 锁标识
     * @return 是否已加锁
     */
    boolean isLocked(String key);

    /**
     * 判断当前线程是否持有锁
     *
     * @param key 锁标识
     * @return 是否持有锁
     */
    boolean isHeldByCurrentThread(String key);

    /**
     * 使用分布式锁执行操作（自动加锁/释放）
     *
     * @param key      锁标识
     * @param supplier 业务逻辑
     * @param <T>      返回值类型
     * @return 业务逻辑返回值
     */
    <T> T executeWithLock(String key, Supplier<T> supplier);

    /**
     * 使用分布式锁执行操作（带超时，自动加锁/释放）
     *
     * @param key       锁标识
     * @param waitTime  等待时间
     * @param leaseTime 租约时间
     * @param timeUnit  时间单位
     * @param supplier  业务逻辑
     * @param <T>       返回值类型
     * @return 业务逻辑返回值，获取锁失败返回 null
     */
    <T> T executeWithLock(String key, long waitTime, long leaseTime, TimeUnit timeUnit, Supplier<T> supplier);

    /**
     * 使用分布式锁执行操作（无返回值）
     *
     * @param key      锁标识
     * @param runnable 业务逻辑
     */
    void executeWithLock(String key, Runnable runnable);
}
