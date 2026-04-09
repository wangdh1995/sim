package com.shforegoer.sim.utils.concurrent;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 异步调用线程池
 */
public class EventProcessThreadPool extends ThreadPoolExecutor {
    public EventProcessThreadPool() {
        super(Runtime.getRuntime().availableProcessors() * 2,
                Runtime.getRuntime().availableProcessors() * 30,
                0L, TimeUnit.MINUTES,
                new ArrayBlockingQueue<Runnable>(1000),
                new CallerRunsPolicy());
    }

    public EventProcessThreadPool(int corePoolSize, int maximumPoolSize, long keepAliveTime) {
        /**
         * (ArrayBlockingQueue读写只有一个锁（效率更高），LinkedBlockingQueue读写锁分离)
         * 将LinkedBlockingQueue即无界队列的大小设置为1000. 使用无界队列 将导致在所有 corePoolSize线程都忙的情况下将新任务加入队列,
         * 这样，创建的线程就不会超过 corePoolSize, 而且当排队的任务超过1000时，将拒绝执行
         */
        super(corePoolSize, maximumPoolSize, keepAliveTime, TimeUnit.SECONDS,
                new ArrayBlockingQueue<Runnable>(100), Executors.defaultThreadFactory());
    }

}
