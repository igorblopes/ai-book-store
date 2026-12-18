package com.aibookstore.adapter.out.ai.guardrail;

import java.util.List;
import java.util.Optional;

import com.aibookstore.domain.guardrail.GuardrailChain;
import com.aibookstore.domain.guardrail.GuardrailResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAdvisorChain;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.core.Ordered;
import reactor.core.publisher.Flux;

public class GuardrailAdvisor implements CallAdvisor, StreamAdvisor {

    public static final String BLOCKED_BY_CONTEXT_KEY = "guardrail.blockedBy";
    public static final int ORDER = Ordered.HIGHEST_PRECEDENCE + 100;
    private static final String OUTPUT_GUARDRAIL = "output";

    private static final Logger log = LoggerFactory.getLogger(GuardrailAdvisor.class);

    private final GuardrailChain guardrailChain;
    private final boolean enabled;

    public GuardrailAdvisor(GuardrailChain guardrailChain, boolean enabled) {
        this.guardrailChain = guardrailChain;
        this.enabled = enabled;
    }

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest request, CallAdvisorChain chain) {
        if (!enabled) {
            return chain.nextCall(request);
        }
        return switch (evaluateInput(request)) {
            case GuardrailResult.Blocked blocked -> refusal(request, blocked.userMessage(), blocked.guardrail());
            case GuardrailResult.Allowed allowed -> {
                ChatClientResponse response = chain.nextCall(withUserText(request, allowed.text()));
                yield findOutputViolation(textOf(response))
                        .map(message -> refusal(request, message, OUTPUT_GUARDRAIL))
                        .orElse(response);
            }
        };
    }

    @Override
    public Flux<ChatClientResponse> adviseStream(ChatClientRequest request, StreamAdvisorChain chain) {
        if (!enabled) {
            return chain.nextStream(request);
        }
        return switch (evaluateInput(request)) {
            case GuardrailResult.Blocked blocked ->
                    Flux.just(refusal(request, blocked.userMessage(), blocked.guardrail()));
            case GuardrailResult.Allowed allowed -> Flux.defer(() -> {
                StringBuilder accumulatedOutput = new StringBuilder();
                return chain.nextStream(withUserText(request, allowed.text()))
                        .handle((chunk, sink) -> {
                            accumulatedOutput.append(textOf(chunk));
                            Optional<String> violation = findOutputViolation(accumulatedOutput.toString());
                            if (violation.isPresent()) {
                                sink.next(refusal(request, "\n\n" + violation.get(), OUTPUT_GUARDRAIL));
                                sink.complete();
                            } else {
                                sink.next(chunk);
                            }
                        });
            });
        };
    }

    private GuardrailResult evaluateInput(ChatClientRequest request) {
        UserMessage userMessage = request.prompt().getUserMessage();
        GuardrailResult result = guardrailChain.evaluateInput(userMessage == null ? "" : userMessage.getText());
        if (result instanceof GuardrailResult.Blocked blocked) {
            log.warn("Input blocked by {}: {}", blocked.guardrail(), blocked.reason());
        }
        return result;
    }

    private Optional<String> findOutputViolation(String output) {
        Optional<String> violation = guardrailChain.findOutputViolation(output);
        violation.ifPresent(message -> log.warn("Output guardrail triggered"));
        return violation;
    }

    private static ChatClientRequest withUserText(ChatClientRequest request, String text) {
        if (text.equals(request.prompt().getUserMessage().getText())) {
            return request;
        }
        return request.mutate().prompt(request.prompt().augmentUserMessage(text)).build();
    }

    private static ChatClientResponse refusal(ChatClientRequest request, String message, String blockedBy) {
        ChatResponse chatResponse = ChatResponse.builder()
                .generations(List.of(new Generation(new AssistantMessage(message))))
                .build();
        return ChatClientResponse.builder()
                .chatResponse(chatResponse)
                .context(request.context())
                .context(BLOCKED_BY_CONTEXT_KEY, blockedBy)
                .build();
    }

    private static String textOf(ChatClientResponse response) {
        if (response.chatResponse() == null || response.chatResponse().getResult() == null) {
            return "";
        }
        String text = response.chatResponse().getResult().getOutput().getText();
        return text == null ? "" : text;
    }

    @Override
    public String getName() {
        return getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return ORDER;
    }
}
