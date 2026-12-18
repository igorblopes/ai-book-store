package com.aibookstore.adapter.in.web.dto;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ChatRequest(
        @Pattern(regexp = "^[A-Za-z0-9_-]{1,64}$", message = "conversationId inválido") String conversationId,
        @NotBlank @Size(max = 4000) String message) {

    public String conversationIdOrNew() {
        return conversationId == null || conversationId.isBlank() ? UUID.randomUUID().toString() : conversationId;
    }
}
