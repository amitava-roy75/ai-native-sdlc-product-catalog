package com.example.ainative.controller;

import com.example.ainative.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/generate")
    public String generate(@RequestBody String requirement) {
        return aiService.generateProject(requirement);
    }
}
