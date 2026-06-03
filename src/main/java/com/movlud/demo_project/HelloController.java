package com.movlud.demo_project;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController

public class HelloController {
    @GetMapping("/hello")
    public String hello() {
        return "Salam, Spring Boot işləyir!";
    }
}
