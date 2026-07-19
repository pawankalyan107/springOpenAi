package com.springaicourse.openai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ChatController {
    private final ChatClient openAiChatClient;
    private final ChatClient deepSeekChatClient;
    private final ChatClient chatClient;

    public ChatController(
            @Qualifier("openAiChatClient") ChatClient openAiChatClient,
            @Qualifier("deepSeekChatClient") ChatClient deepSeekChatClient,
            ChatClient.Builder chatClientBuilder) {
        this.openAiChatClient = openAiChatClient;
        this.deepSeekChatClient = deepSeekChatClient;
        this.chatClient = chatClientBuilder.defaultSystem("Answer in one sentence").build();
    }

    @GetMapping("/chat")
    public String chat(
            @RequestParam("message") String message,
            @RequestParam(value = "provider", defaultValue = "openai") String provider) {
        return chatClient(provider).prompt(message).call().content();
    }

    @GetMapping("/ask")
    public String ask(@RequestParam("message") String message) {
        return chatClient.prompt(message).call().content();
    }

    private ChatClient chatClient(String provider) {
        return switch (normalizeProvider(provider)) {
            case "deepseek" -> deepSeekChatClient;
            case "openai" -> openAiChatClient;
            default -> throw new IllegalArgumentException("Unsupported provider: " + provider);
        };
    }

    private String normalizeProvider(String provider) {
        return provider.trim().replace("\"", "").toLowerCase();
    }
}
