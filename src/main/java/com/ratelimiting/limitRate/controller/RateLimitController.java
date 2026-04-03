package com.ratelimiting.limitRate.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RateLimitController {

    @PostMapping("/greeting")
    public String sayHello(){
        return "WITHING LIMIT";
    }
}
