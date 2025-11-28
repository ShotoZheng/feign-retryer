package com.shoto.feign.retryer.client;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

public interface CardServiceClient {

    @GetMapping(value = "/card-client-api/capi/v1/rebate/claim/config/query-by-uid", consumes = MediaType.APPLICATION_JSON_VALUE)
    Object queryConfigByUid(@RequestParam("userId") Integer userId);
}
