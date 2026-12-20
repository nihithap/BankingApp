package com.bank.ai.dto;

import java.time.LocalDateTime;

public record ChatResponse(
    String reply,
    String intent,
    String suggestedAction,
    LocalDateTime timestamp
) {}
