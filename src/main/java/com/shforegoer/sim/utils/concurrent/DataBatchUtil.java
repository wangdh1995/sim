package com.shforegoer.sim.utils.concurrent;

import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * 数据批量处理工具类
 */
public class DataBatchUtil {
    private static final Logger Log = LoggerFactory.getLogger(DataBatchUtil.class);

    public static <T> void batchHandle(List<HandleTask> taskList, ThreadPoolExecutor threadPool, Long milliseconds) {
        if (CollectionUtils.isEmpty(taskList)) {
            return;
        }
        final CountDownLatch countDownLatch = new CountDownLatch(taskList.size());
        for (HandleTask task : taskList) {
            threadPool.execute(()->{
                try {
                    task.execute();
                } catch (Exception e) {
                    Log.error("[DataBatchUtil] batchHandle error, HandleTask class=={}", task.getClass().getSimpleName(), e);
                } finally {
                    countDownLatch.countDown();
                }
            });
        }
        try {
            if (milliseconds == null) {
                milliseconds = 500L;
            }
            countDownLatch.await(milliseconds, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            Log.error("[DataBatchUtil] batchHandle countDownLatch countdown error.", e);
        }
    }
}