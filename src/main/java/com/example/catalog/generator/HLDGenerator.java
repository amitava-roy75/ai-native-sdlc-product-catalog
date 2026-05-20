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
public class HLDGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        // Read TRD
        String trdContent = Files.readString(
                Paths.get("generated/trd/TRD.md")
        );

        String prompt = """
                Generate a detailed High-Level Design (HLD)
                for an E-Commerce Product Catalog Platform.

                TRD:
                %s

                Architecture Requirements:
                - Use Microservices Architecture
                - Product Service for onboarding
                - Search Service for product search
                - API Gateway based routing
                - PostgreSQL database initially
                - Search Service should use abstraction layer for search providers
                - Design Search Service to support future OpenSearch integration
                - Kubernetes/EKS deployment ready
                - REST-based communication
                - Future Kafka integration support

                Design Constraints:
                - Current search backend should be PostgreSQL
                - Future migration to OpenSearch should require minimal changes
                - Use interface-based extensible architecture
                - Search Service should be loosely coupled with search backend

                Include:
                1. System Overview
                2. Microservices Architecture
                3. Product Service Design
                4. Search Service Design
                5. Search Provider Abstraction
                6. API Gateway Design
                7. Database Architecture
                8. Inter-Service Communication
                9. Scalability Strategy
                10. Security Considerations
                11. Deployment Architecture
                12. Future OpenSearch Migration Strategy
                13. Future Enhancements

                Include simple ASCII architecture diagrams.

                Return ONLY markdown content.
                """.formatted(trdContent);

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
                    "maxTokens": 4000,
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
                "generated/hld/HLD-response.json",
                responseBody
        );

        // Parse response
        JsonNode rootNode = objectMapper.readTree(responseBody);

        String generatedHLD = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        // Save markdown
        FileUtil.writeFile(
                "generated/hld/HLD.md",
                generatedHLD
        );
    }
}