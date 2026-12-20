package com.bank.ai.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record SpendingInsightResponse(
    Long customerId,
    BigDecimal totalSpent,
    BigDecimal totalReceived,
    BigDecimal netCashFlow,
    Map<String, BigDecimal> categoryBreakdown,
    String financialHealthScore,
    List<String> recommendations
) {}
