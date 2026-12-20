package com.bank.ai.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.account.dto.response.ApiResponse;
import com.bank.ai.dto.ChatRequest;
import com.bank.ai.dto.ChatResponse;
import com.bank.ai.dto.SpendingInsightResponse;
import com.bank.ai.service.AiAdvisorService;

@RestController
@RequestMapping("/api/v1/ai")
public class AiAdvisorController {

    private final AiAdvisorService aiAdvisorService;

    public AiAdvisorController(AiAdvisorService aiAdvisorService) {
        this.aiAdvisorService = aiAdvisorService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatResponse>> chat(@RequestBody ChatRequest request) {
        ChatResponse response = aiAdvisorService.processChat(request);
        return ResponseEntity.ok(ApiResponse.success("AI response generated", response));
    }

    @GetMapping("/insights/customer/{customerId}")
    public ResponseEntity<ApiResponse<SpendingInsightResponse>> getInsights(@PathVariable Long customerId) {
        SpendingInsightResponse response = aiAdvisorService.generateSpendingInsights(customerId);
        return ResponseEntity.ok(ApiResponse.success("Financial insights generated", response));
    }
}
