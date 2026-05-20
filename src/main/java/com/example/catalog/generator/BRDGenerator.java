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
public class BRDGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate(String requirement) throws Exception {

        String prompt = """
                Generate a detailed Business Requirement Document (BRD)
                for an E-Commerce Product Catalog Platform.

                Business Requirement:
                %s

                Include:
                1. Business Overview
                2. Objectives
                3. Actors
                4. Functional Requirements
                5. Non-Functional Requirements
                6. Assumptions
                7. Future Enhancements

                Return ONLY markdown content.
                """.formatted(requirement);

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
                    "maxTokens": 2000,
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

        // Save raw response for debugging
        FileUtil.writeFile(
                "generated/brd/BRD-response.json",
                responseBody
        );

        // Parse JSON response
        JsonNode rootNode = objectMapper.readTree(responseBody);

        String generatedBRD = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        // Save clean markdown
        FileUtil.writeFile(
                "generated/brd/BRD.md",
                generatedBRD
        );
    }
}