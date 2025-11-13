package com.reliaquest.api.client;

import feign.Logger;
import feign.RetryableException;
import feign.Retryer;
import feign.codec.ErrorDecoder;
import java.util.concurrent.TimeUnit;
import org.springframework.context.annotation.Bean;

public class MockEmployeeFeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new MockEmployeeFeignErrorDecoder();
    }

    @Bean
    public Retryer feignRetryer() {
        return new ExponentialRetryer(250, 2000, 5);
    }

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.BASIC;
    }

    static class ExponentialRetryer implements Retryer {
        private final long initialIntervalMs;
        private final long maxIntervalMs;
        private final int maxAttempts;
        private int attempt = 1;
        private long currentIntervalMs;

        ExponentialRetryer(long initialIntervalMs, long maxIntervalMs, int maxAttempts) {
            this.initialIntervalMs = initialIntervalMs;
            this.maxIntervalMs = maxIntervalMs;
            this.maxAttempts = maxAttempts;
            this.currentIntervalMs = initialIntervalMs;
        }

        @Override
        public void continueOrPropagate(RetryableException e) {
            if (attempt++ >= maxAttempts) {
                throw e;
            }
            try {
                TimeUnit.MILLISECONDS.sleep(currentIntervalMs);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                throw e;
            }
            currentIntervalMs = Math.min(maxIntervalMs, (long) (currentIntervalMs * 2.0));
        }

        @Override
        public Retryer clone() {
            return new ExponentialRetryer(initialIntervalMs, maxIntervalMs, maxAttempts);
        }
    }
}
