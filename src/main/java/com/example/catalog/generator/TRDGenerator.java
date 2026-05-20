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

import java.nio.file.Files;
import java.nio.file.Paths;

@Component
public class TRDGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        // Read BRD content
        String brdContent = Files.readString(
                Paths.get("generated/brd/BRD.md")
        );

        String prompt = """
                Generate a detailed Technical Requirement Document (TRD)
                based on the following BRD.

                BRD:
                %s

                Include:
                1. System Overview
                2. Technical Architecture
                3. API Specifications
                4. Provide SWAGGER documentaion for the above API soecification
                5. Database Design
                6. Module Breakdown
                7. Validation Rules
                8. Scalability Considerations
                9. Security Considerations
                10. Deployment Considerations

                Use:
                - Spring Boot
                - PostgreSQL
                - Gradle
                - REST APIs
                - Kubernetes/EKS readiness

                Return ONLY markdown content.
                """.formatted(brdContent);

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
                    "maxTokens": 3000,
                    "temperature": 0.2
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

        // Save raw response
        FileUtil.writeFile(
                "generated/trd/TRD-response.json",
                responseBody
        );

        // Parse response
        JsonNode rootNode = objectMapper.readTree(responseBody);

        String generatedTRD = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        // Save clean markdown
        FileUtil.writeFile(
                "generated/trd/TRD.md",
                generatedTRD
        );
    }
}