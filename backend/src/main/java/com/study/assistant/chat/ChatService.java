package com.study.assistant.chat;

import com.study.assistant.claude.ClaudeClient;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ClaudeClient claudeClient;

    public ChatService(ClaudeClient claudeClient) {
        this.claudeClient = claudeClient;
    }

    public String reply(String message) {
        return claudeClient.complete(message);
    }
}