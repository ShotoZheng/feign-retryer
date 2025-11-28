package com.shoto.feign.retryer.controller;

import com.shoto.feign.retryer.client.CardServiceClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CardServiceClientDemo {

    @Autowired
    private CardServiceClient cardServiceClient;

    @RequestMapping("/testCardServiceClient")
    public void testCardServiceClient() {
        Object res = cardServiceClient.queryConfigByUid(10169718);
        System.out.println(res);
    }

}
