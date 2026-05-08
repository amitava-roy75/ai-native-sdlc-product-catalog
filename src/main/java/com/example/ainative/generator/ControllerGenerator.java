package com.example.ainative.generator;

import com.example.ainative.util.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.*;

@Component
public class ControllerGenerator {

    @Autowired
    private BedrockRuntimeClient client;

    public void generate(String requirement) throws Exception {

        String prompt = "Generate ONLY Spring Boot REST controller Java code. No markdown. No explanation. " + requirement;

        ContentBlock contentBlock = ContentBlock.fromText(prompt);

        Message message = Message.builder()
                .role(ConversationRole.USER)
                .content(contentBlock)
                .build();

        ConverseRequest request = ConverseRequest.builder()
                .modelId("us.amazon.nova-2-lite-v1:0")
                .messages(message)
                .inferenceConfig(
                        InferenceConfiguration.builder()
                                .maxTokens(800)
                                .temperature(0.2f)
                                .build()
                )
                .build();

        ConverseResponse response = client.converse(request);

        String generatedCode = response.output()
                .message()
                .content()
                .get(0)
                .text();

        FileUtil.writeFile(
                "generated/src/main/java/com/example/generated/controller/TodoController.java",
                generatedCode
        );
    }
}
