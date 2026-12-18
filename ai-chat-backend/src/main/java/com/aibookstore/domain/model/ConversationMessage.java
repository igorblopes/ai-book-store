package com.aibookstore.domain.model;

import java.time.Instant;

public record ConversationMessage(MessageRole role, String text, Instant timestamp) {
}
