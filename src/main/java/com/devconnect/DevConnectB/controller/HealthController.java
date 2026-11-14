package com.devconnect.DevConnectB.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {
    @GetMapping("/health")

    public String getHealth (){
        return "spring boot app running healthy";
    }

}
