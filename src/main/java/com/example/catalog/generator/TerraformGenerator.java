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
public class TerraformGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    private final ObjectMapper objectMapper = new ObjectMapper();

    public void generate() throws Exception {

        String prompt = """
                Generate production-ready Terraform scripts
                for deploying a Product Catalog Platform on AWS.

                Infrastructure Requirements:
                - VPC
                - Public and Private Subnets
                - EKS Cluster
                - EKS Node Group
                - Security Groups
                - IAM Roles
                - PostgreSQL RDS
                - Internet Gateway
                - Route Tables

                Requirements:
                - Use Terraform best practices
                - AWS provider
                - Production-ready code
                - Terraform 1.x compatible

                Generate:
                - provider.tf
                - main.tf
                - variables.tf
                - outputs.tf
                - terraform.tfvars

                Return ONLY Terraform content.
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
                    "maxTokens": 6000,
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

        String generatedTerraform = rootNode
                .path("output")
                .path("message")
                .path("content")
                .get(0)
                .path("text")
                .asText();

        generatedTerraform = generatedTerraform
                .replace("```terraform", "")
                .replace("```hcl", "")
                .replace("```", "")
                .trim();

        FileUtil.writeFile(
                "generated/deployment/terraform/terraform-generated.txt",
                generatedTerraform
        );
    }
}