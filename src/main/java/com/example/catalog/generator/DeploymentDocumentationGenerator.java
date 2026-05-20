package com.example.catalog.generator;

import com.example.catalog.util.FileUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;

@Component
public class DeploymentDocumentationGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        String prompt = """
                Generate a production-ready deployment document
                for a Spring Boot microservice-based Product Catalog Platform.

                Include:
                1. Local Build Instructions
                2. Local Run Instructions
                3. Gradle Build Commands
                4. Docker Build Instructions
                5. Docker Run Instructions
                6. Kubernetes Deployment Steps
                7. EKS Deployment Steps
                8. Environment Variables
                9. Scaling Strategy
                10. Monitoring & Logging
                11. Health Checks
                12. CI/CD Recommendations
                13. Security Best Practices
                14. Future Enhancements
                15. Terraform Infrastructure Setup
                16. Terraform Deployment Steps
                17. Infrastructure Provisioning Commands

                Technology Stack:
                - Spring Boot
                - PostgreSQL
                - Docker
                - Kubernetes
                - AWS EKS
                - Terraform
                - Gradle

                Requirements:
                - Production-ready document
                - Enterprise deployment guidance
                - Use markdown format
                - Include commands wherever applicable

                Return ONLY markdown content.
                """;

        String escapedPrompt = prompt
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");

        String requestBody = """
                {
                  "messages": [
                    {
                      "role": "user",
                      "content": [
                        {
                          "text": "%s"
                        }
                      ]
                    }
                  ],
                  "inferenceConfig": {
                    "maxTokens": 5000,
                    "temperature": 0.1
                  }
                }
                """.formatted(escapedPrompt);

        InvokeModelRequest request = InvokeModelRequest.builder()
                .modelId("us.amazon.nova-lite-v1:0")
                .contentType("application/json")
                .accept("application/json")
                .body(SdkBytes.fromUtf8String(requestBody))
                .build();

        InvokeModelResponse response = client.invokeModel(request);

        String responseBody = response.body().asUtf8String();

        JsonNode rootNode = objectMapper.readTree(responseBody);

        String generatedDoc = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        generatedDoc = generatedDoc
                .replace("```markdown", "")
                .replace("```", "")
                .trim();

        FileUtil.writeFile(
                "generated/deployment/DEPLOYMENT.md",
                generatedDoc
        );
    }
}