package com.shoto.feign.retryer.config;

import com.alibaba.fastjson2.JSON;
import com.shoto.feign.retryer.client.CardServiceClient;
import feign.Feign;
import feign.FeignException;
import feign.Response;
import feign.Retryer;
import feign.codec.Decoder;
import feign.okhttp.OkHttpClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.cloud.openfeign.support.SpringMvcContract;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.io.IOException;
import java.lang.reflect.Type;

@Slf4j
@Configuration
public class CardFeignClientConfig {

    @Autowired
    private OkHttpClient okHttpClient;

    @Autowired
    private Retryer feignRetryer;

    @Bean
    public CardServiceClient cardClient() {
        return Feign.builder()
                .client(okHttpClient)
                .retryer(feignRetryer) // 重试器
//                .addCapability(new ValidationCapability()) // 参数校验
                .encoder(new SpringEncoder(httpMessageConverters()))
                .decoder(new LoggingDecoder(new ResponseEntityDecoder(new SpringDecoder(httpMessageConverters()))))
                .contract(new SpringMvcContract())
//                .requestInterceptor(new SignAuthRequestInterceptor(upayApiInfoManager.getApiKey(), upayApiInfoManager.getApiSecretKey())) // 拦截器
                .target(CardServiceClient.class, "http://localhost:9101");
    }

    private ObjectFactory<HttpMessageConverters> httpMessageConverters() {
        return () -> new HttpMessageConverters(new MappingJackson2HttpMessageConverter());
    }

    public class LoggingDecoder implements Decoder {
        private final Decoder delegate;

        public LoggingDecoder(Decoder delegate) {
            this.delegate = delegate;
        }

        @Override
        public Object decode(Response response, Type type) throws IOException, FeignException {
            Object responseBody = delegate.decode(response, type);
            log.info("Feign Response Body: {}", JSON.toJSONString(responseBody));
            return responseBody;
        }
    }
}
