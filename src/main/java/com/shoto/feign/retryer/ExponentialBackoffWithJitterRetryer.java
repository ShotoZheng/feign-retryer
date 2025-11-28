package com.shoto.feign.retryer;

import feign.RetryableException;
import feign.Retryer;
import lombok.extern.slf4j.Slf4j;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Slf4j
public class ExponentialBackoffWithJitterRetryer implements Retryer {

    private final int maxAttempts;
    private final long baseSleepTimeMs;
    private final long maxSleepTimeMs;
    private final double jitterFactor;
    private final Random random = new Random();

    private int attempt = 1;

    public ExponentialBackoffWithJitterRetryer() {
        this(5, 1000L, 30000L, 0.2);
    }

    public ExponentialBackoffWithJitterRetryer(int maxAttempts, long baseSleepTimeMs,
                                               long maxSleepTimeMs, double jitterFactor) {
        this.maxAttempts = maxAttempts;
        this.baseSleepTimeMs = baseSleepTimeMs;
        this.maxSleepTimeMs = maxSleepTimeMs;
        this.jitterFactor = jitterFactor;
    }

    @Override
    public void continueOrPropagate(RetryableException e) {
        if (attempt++ >= maxAttempts) {
            throw e;
        }

        long waitTime = calculateWaitTime();
        log.warn("Feign调用失败，正在进行第{}次重试，等待{}ms。异常: {}",
                attempt - 1, waitTime, e.getMessage());

        try {
            TimeUnit.MILLISECONDS.sleep(waitTime);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    /**
     * 计算带抖动的指数退避等待时间
     */
    private long calculateWaitTime() {
        // 指数退避: base * 2^(attempt-1)
        long exponentialWait = (long) (baseSleepTimeMs * Math.pow(2, attempt - 2));

        // 限制最大等待时间
        long cappedWait = Math.min(exponentialWait, maxSleepTimeMs);

        // 添加随机抖动: ±(jitterFactor * cappedWait)
        long jitterRange = (long) (cappedWait * jitterFactor);
        long jitter = (long) (random.nextDouble() * jitterRange * 2 - jitterRange);

        return Math.max(100, cappedWait + jitter); // 确保至少等待100ms
    }

    @Override
    public Retryer clone() {
        return new ExponentialBackoffWithJitterRetryer(maxAttempts, baseSleepTimeMs, maxSleepTimeMs, jitterFactor);
    }
}
