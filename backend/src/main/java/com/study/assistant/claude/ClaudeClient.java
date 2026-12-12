package com.study.assistant.claude;
import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.anthropic.core.http.StreamResponse;
import com.anthropic.models.messages.Message;
import com.anthropic.models.messages.MessageCreateParams;

import java.util.function.Consumer;
import java.util.stream.Collectors;

import com.anthropic.models.messages.RawMessageStreamEvent;
import com.study.assistant.config.ClaudeProperties;
import org.springframework.stereotype.Component;

@Component
public class ClaudeClient {
    private final AnthropicClient client;
    private final ClaudeProperties props;

    public ClaudeClient(ClaudeProperties props) {
        this.props = props;
        this.client = AnthropicOkHttpClient.builder()
                .apiKey(props.apiKey())
                .build()  /* build the SDK client with props.apiKey() */;
    }

    public String complete(String userMessage) {
        // 1. build the request params
        MessageCreateParams params = MessageCreateParams.builder()
                .model(props.model())
                .maxTokens(props.maxTokens())
                .addUserMessage(userMessage)
                .build();

        // 2. call the Messages API
        Message message = client.messages().create(params);

        // 3. pull the text out of the response
        return message.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .collect(Collectors.joining());
    }

    public void stream(String userMessage, Consumer<String> onToken) {
        MessageCreateParams params = MessageCreateParams.builder()
                .model(props.model())
                .maxTokens(props.maxTokens())
                .addUserMessage(userMessage)
                .build();


        try (StreamResponse<RawMessageStreamEvent> stream =
                     client.messages().createStreaming(params)) {
            stream.stream()
                    .flatMap(event -> event.contentBlockDelta().stream())
                    .flatMap(delta -> delta.delta().text().stream())
                    .forEach(textDelta -> onToken.accept(textDelta.text()));
        }
    }
}
