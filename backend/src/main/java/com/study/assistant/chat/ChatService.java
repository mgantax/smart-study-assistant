package com.study.assistant.chat;

import com.study.assistant.claude.ClaudeClient;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.io.IOException;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@Service
public class ChatService {

    private final ClaudeClient claudeClient;

    public ChatService(ClaudeClient claudeClient) {
        this.claudeClient = claudeClient;

    }

    public String reply(String message) {
        return claudeClient.complete(message);
    }

    private static final Logger log = LoggerFactory.getLogger(ChatService.class);

    public SseEmitter stream(String message) {
        SseEmitter emitter = new SseEmitter(0L); // 0 = never time out

        Thread.ofVirtual().start(() -> {
            try {
                claudeClient.stream(message,
                        token -> send(emitter, "token", Map.of("text", token)));
                send(emitter, "done", Map.of());
                emitter.complete();
            } catch (ClientDisconnectedException e) {
                log.info("Client disconnected, stopping stream");
                // Nothing to send; the connection is already gone.
            } catch (Exception e) {
                log.error("Streaming failed", e);
                try {
                    send(emitter, "error", Map.of("message", "AI service is unavailable"));
                } catch (ClientDisconnectedException ignored) {
                    // client left while we were reporting the error
                }
                emitter.complete();
            }
        });

        return emitter;
    }
    private static class ClientDisconnectedException extends RuntimeException {
        ClientDisconnectedException(Throwable cause) {
            super(cause);
        }
    }

    private void send(SseEmitter emitter, String eventName, Object data) {
        try {
            emitter.send(SseEmitter.event().name(eventName).data(data));
        } catch (IOException e) {
            // Lambdas can't throw checked exceptions, so wrap it.
            throw new ClientDisconnectedException(e);
        }
    }
}
