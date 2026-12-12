package com.study.assistant.web;

import com.study.assistant.chat.ChatService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

// + the Spring web annotation imports

@RestController                                  // marks this as a REST controller
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/api/chat")                 // maps POST requests to this path
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {   // body of the request
        String reply = chatService.reply(request.message());
        return new ChatResponse(reply);
    }
    @PostMapping(path = "/api/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter stream(@Valid @RequestBody ChatRequest request) {
        return chatService.stream(request.message());
    }
}