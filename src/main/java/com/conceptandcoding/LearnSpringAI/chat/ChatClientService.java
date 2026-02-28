package com.conceptandcoding.LearnSpringAI.chat;


import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.ai.openai.api.ResponseFormat;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatClientService {

     ChatModel openAiChatModel;
     ChatModel anthropicChatModel;

    public ChatClientService(
            @Qualifier("openAiChatModel") ChatModel openAiModel,
            @Qualifier("anthropicChatModel") ChatModel anthropicModel) {
        this.openAiChatModel = openAiModel;
        this.anthropicChatModel = anthropicModel;
    }


    public String chatWithOpenAI(String message) {

        ResponseFormat responseFormat = ResponseFormat.builder()
                .type(ResponseFormat.Type.JSON_SCHEMA)
                .jsonSchema("""
                            {
                              "type": "object",
                              "properties": {
                                "title": { "type": "string" },
                                "tags": {
                                  "type": "array",
                                  "items": { "type": "string" }
                                }
                              },
                              "required": ["title", "tags"],
                              "additionalProperties": false
                            }
                        """)
                .build();

        Prompt prompt = new Prompt(
                List.of(
                        new SystemMessage("You are a tutor."),
                        new UserMessage(message)
                ),

                OpenAiChatOptions.builder()
                        .model("gpt-4o-mini")
                        .responseFormat(responseFormat)
                        .build()
        );

        ChatResponse chatResponse = openAiChatModel.call(prompt);
        return chatResponse.getResult().getOutput().getText();
    }

    public String chatWithAnthropic(String message) {

        Prompt prompt = new Prompt(
                List.of(
                        new SystemMessage("You are a tutor."),
                        new UserMessage("Explain polymorphism in short")
                ),

                OpenAiChatOptions.builder()
                        .model("claude model here")
                        .temperature(0.5)
                        .N(1) // ask for 1 completions
                        .build()
        );

        ChatResponse chatResponse = anthropicChatModel.call(prompt);
        return chatResponse.getResult().getOutput().getText();
    }
}


