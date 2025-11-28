package com.shoto.feign.retryer.config;

import com.shoto.feign.retryer.ExponentialBackoffWithJitterRetryer;
import feign.Logger;
import feign.Retryer;
import feign.okhttp.OkHttpClient;
import okhttp3.ConnectionPool;
import okhttp3.Dispatcher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

@Configuration
public class FeignClientConfig {

    @Bean
    public OkHttpClient okHttpClient() {
        Dispatcher dispatcher = new Dispatcher();
        dispatcher.setMaxRequests(30);
        dispatcher.setMaxRequestsPerHost(30);
        return new OkHttpClient(new okhttp3.OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(5, TimeUnit.SECONDS)
                .writeTimeout(5, TimeUnit.SECONDS)
                .callTimeout(10, TimeUnit.SECONDS)
                .connectionPool(new ConnectionPool(30, 5, TimeUnit.MINUTES))
                .dispatcher(dispatcher)
                .build());
    }

    @Bean
    public Logger.Level feignLoggerLevel() {
        return Logger.Level.FULL;
    }

    @Bean
    public Retryer feignRetryer() {
        return new ExponentialBackoffWithJitterRetryer(5, 1000L, 30000L, 0.2);
    }
}