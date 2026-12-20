package com.bank.ai.service;

import com.bank.ai.dto.ChatRequest;
import com.bank.ai.dto.ChatResponse;
import com.bank.ai.dto.SpendingInsightResponse;

public interface AiAdvisorService {

    ChatResponse processChat(ChatRequest request);

    SpendingInsightResponse generateSpendingInsights(Long customerId);
}
