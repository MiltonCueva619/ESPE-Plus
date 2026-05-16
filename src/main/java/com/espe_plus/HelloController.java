package com.espe_plus;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {
    private final ESPEPlusAIService aiService;
    public HelloController(ESPEPlusAIService aiService){
        this.aiService = aiService;
    }
    @GetMapping("/")
    public String hello(){
        return this.aiService.generateGreeting();
    }
}
