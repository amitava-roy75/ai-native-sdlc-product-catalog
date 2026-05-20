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
public class ProductEntityGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        String prompt = """
                Generate ONLY a production-ready Spring Boot JPA entity class.

                Entity Name:
                Product

                Fields:
                - id
                - name
                - description
                - category
                - price
                - inventoryCount

                Requirements:
                - Java 17
                - JPA annotations
                - Lombok annotations
                - Serializable
                - Use BigDecimal for price
                - Use proper validation annotations
                - Production-ready code

                Return ONLY valid Java code.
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
                    "maxTokens": 2000,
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

        String generatedCode = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        generatedCode = generatedCode
                .replace("```java", "")
                .replace("```", "")
                .trim();

        FileUtil.writeFile(
                "generated-code/product-service/src/main/java/com/example/product/entity/Product.java",
                generatedCode
        );
    }
}