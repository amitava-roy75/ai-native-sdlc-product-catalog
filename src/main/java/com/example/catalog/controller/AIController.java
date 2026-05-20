package com.example.catalog.controller;

import com.example.catalog.service.AIService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ai")
public class AIController {

    @Autowired
    private AIService aiService;

    @PostMapping("/generate/brd")
    public String generateBRD(@RequestBody String requirement) {

        return aiService.generateBRD(requirement);
    }

    @PostMapping("/generate/trd")
    public String generateTRD() {

        return aiService.generateTRD();
    }

    @PostMapping("/generate/hld")
    public String generateHLD() {

        return aiService.generateHLD();
    }

    @PostMapping("/generate/diagrams")
    public String generateArchitectureDiagrams() {

        return aiService.generateArchitectureDiagrams();
    }
    @PostMapping("/generate/product-service")
    public String generateProductServiceCode() {

        return aiService.generateProductServiceCode();
    }
    @PostMapping("/generate/unit-tests")
    public String generateUnitTests() {

        return aiService.generateUnitTests();
    }

    @PostMapping("/generate/integration-tests")
    public String generateIntegrationTests() {

        return aiService.generateIntegrationTests();
    }

    @PostMapping("/generate/deployment-docs")
    public String generateDeploymentDocumentation() {

        return aiService.generateDeploymentDocumentation();
    }

    @PostMapping("/generate/terraform")
    public String generateTerraformScripts() {

        return aiService.generateTerraformScripts();
    }
}