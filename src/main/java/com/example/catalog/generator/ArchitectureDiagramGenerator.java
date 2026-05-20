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
public class ArchitectureDiagramGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        // Read HLD
        String hldContent = Files.readString(
                Paths.get("generated/hld/HLD.md")
        );

        String prompt = """
                Generate architecture diagrams for the following HLD.

                HLD:
                %s

                Generate:
                1. System Architecture Diagram
                2. Deployment Diagram
                3. Future Search Extensibility Diagram
                4. Product Search Sequence Diagram

                IMPORTANT REQUIREMENTS:
                - Generate Mermaid syntax ONLY
                - Do NOT generate markdown explanation
                - Do NOT generate ASCII diagrams
                - Do NOT generate triple backticks
                - Do NOT generate ```mermaid
                - Use Mermaid v10.9.0 compatible syntax
                - Use ONLY:
                    * flowchart TD
                    * sequenceDiagram

                Mermaid Rules:
                - Node IDs must not contain spaces
                - Use quoted labels
                - Keep syntax simple and valid

                Example:

                flowchart TD
                    Client["Client"] --> APIGateway["API Gateway"]
                    APIGateway --> ProductService["Product Service"]

                Architecture Requirements:
                - Use Microservices Architecture
                - Include:
                    * API Gateway
                    * Product Service
                    * Search Service
                    * PostgreSQL
                    * Future OpenSearch integration
                    * Kubernetes/EKS deployment

                Return ONLY valid Mermaid syntax.
                """.formatted(hldContent);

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

        // Save raw response
        FileUtil.writeFile(
                "generated/diagrams/diagram-response.json",
                responseBody
        );

        // Parse response
        JsonNode rootNode = objectMapper.readTree(responseBody);

        String generatedDiagrams = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        // Clean unwanted markdown wrappers if model still returns them
        generatedDiagrams = generatedDiagrams
                .replace("```mermaid", "")
                .replace("```", "")
                .trim();

        // Save final Mermaid file
        FileUtil.writeFile(
                "generated/diagrams/architecture-diagrams.mmd",
                generatedDiagrams
        );
    }
}