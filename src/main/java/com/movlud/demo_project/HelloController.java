package com.movlud.demo_project;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
//qeyd burada @RequestMapping yoxdu, cunki cdmi bir metodumuz var. ona gore bize base path lazim deyil

public class HelloController {
    @GetMapping("/hello")      // hello yazilanda asagidaki metodu cagir // birbaşa tam endpoint path
    public String hello() {
        return "Salam, Spring Boot işləyir!";
    }
}
