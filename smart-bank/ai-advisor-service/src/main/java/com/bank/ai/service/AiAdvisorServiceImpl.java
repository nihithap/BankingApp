package com.bank.ai.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.bank.ai.client.AccountClient;
import com.bank.ai.client.TransactionClient;
import com.bank.ai.client.TransactionClient.TransactionDto;
import com.bank.ai.dto.ChatRequest;
import com.bank.ai.dto.ChatResponse;
import com.bank.ai.dto.SpendingInsightResponse;

@Service
public class AiAdvisorServiceImpl implements AiAdvisorService {

    private static final Logger log = LoggerFactory.getLogger(AiAdvisorServiceImpl.class);

    private final AccountClient accountClient;
    private final TransactionClient transactionClient;

    public AiAdvisorServiceImpl(AccountClient accountClient, TransactionClient transactionClient) {
        this.accountClient = accountClient;
        this.transactionClient = transactionClient;
    }

    @Override
    public ChatResponse processChat(ChatRequest request) {
        String msg = (request.message() != null) ? request.message().toLowerCase().trim() : "";
        log.info("Processing AI Chat query: '{}' for customer: {}", msg, request.customerId());

        if (msg.contains("balance") || msg.contains("how much") || msg.contains("account balance")) {
            if (request.accountNumber() != null && !request.accountNumber().isBlank()) {
                try {
                    var balanceResp = accountClient.getBalance(request.accountNumber());
                    if (balanceResp != null && balanceResp.data() != null) {
                        return new ChatResponse(
                            "Your current balance for account " + request.accountNumber() + " is $" + balanceResp.data().balance() + " " + balanceResp.data().currency() + ".",
                            "BALANCE_INQUIRY",
                            "VIEW_TRANSACTIONS",
                            LocalDateTime.now()
                        );
                    }
                } catch (Exception e) {
                    log.warn("Could not fetch balance from account-service: {}", e.getMessage());
                }
            }
            return new ChatResponse(
                "You can check your live balance on the Accounts Overview dashboard or select an account number to ask me directly.",
                "BALANCE_INQUIRY",
                "SELECT_ACCOUNT",
                LocalDateTime.now()
            );
        }

        if (msg.contains("transfer") || msg.contains("send money") || msg.contains("pay")) {
            return new ChatResponse(
                "To transfer funds, provide the source account, target account number, and amount in the Transfer tab. Transfers are processed instantly with zero fee!",
                "TRANSFER_GUIDE",
                "OPEN_TRANSFER_MODAL",
                LocalDateTime.now()
            );
        }

        if (msg.contains("loan") || msg.contains("interest") || msg.contains("mortgage")) {
            return new ChatResponse(
                "Smart Bank offers Personal Loans at 5.49% APR and Home Mortgages at 6.15% APR. Pre-approved customers can receive instant disbursements up to $50,000.",
                "LOAN_INQUIRY",
                "APPLY_LOAN",
                LocalDateTime.now()
            );
        }

        if (msg.contains("spending") || msg.contains("budget") || msg.contains("insights") || msg.contains("expense")) {
            return new ChatResponse(
                "Based on your recent transactions, your top spending is categorized into Transfers, Bills, and General Expenses. Check the Insights tab for an in-depth breakdown!",
                "SPENDING_INSIGHTS",
                "VIEW_INSIGHTS",
                LocalDateTime.now()
            );
        }

        if (msg.contains("hello") || msg.contains("hi") || msg.contains("hey")) {
            return new ChatResponse(
                "Hello! I am your Smart Bank AI Financial Advisor. Ask me about your balance, how to transfer funds, spending analytics, or loan interest rates!",
                "GREETING",
                "EXPLORE_FEATURES",
                LocalDateTime.now()
            );
        }

        // Default intelligent assistance
        return new ChatResponse(
            "I'm here to assist with your banking needs! You can ask: 'What is my balance?', 'How do I transfer funds?', 'Give me spending tips', or 'What are current loan rates?'.",
            "GENERAL_ASSISTANCE",
            "HELP",
            LocalDateTime.now()
        );
    }

    @Override
    public SpendingInsightResponse generateSpendingInsights(Long customerId) {
        BigDecimal totalSpent = BigDecimal.ZERO;
        BigDecimal totalReceived = BigDecimal.ZERO;
        Map<String, BigDecimal> breakdown = new HashMap<>();
        breakdown.put("Transfers", BigDecimal.ZERO);
        breakdown.put("Withdrawals", BigDecimal.ZERO);
        breakdown.put("Deposits", BigDecimal.ZERO);
        breakdown.put("Utilities & Others", BigDecimal.ZERO);

        try {
            var txResp = transactionClient.getTransactionsByCustomer(customerId);
            if (txResp != null && txResp.data() != null) {
                for (TransactionDto tx : txResp.data()) {
                    if ("WITHDRAWAL".equalsIgnoreCase(tx.type())) {
                        totalSpent = totalSpent.add(tx.amount());
                        breakdown.put("Withdrawals", breakdown.get("Withdrawals").add(tx.amount()));
                    } else if ("TRANSFER".equalsIgnoreCase(tx.type())) {
                        totalSpent = totalSpent.add(tx.amount());
                        breakdown.put("Transfers", breakdown.get("Transfers").add(tx.amount()));
                    } else if ("DEPOSIT".equalsIgnoreCase(tx.type())) {
                        totalReceived = totalReceived.add(tx.amount());
                        breakdown.put("Deposits", breakdown.get("Deposits").add(tx.amount()));
                    }
                }
            }
        } catch (Exception e) {
            log.warn("Could not fetch transactions for insights: {}", e.getMessage());
        }

        BigDecimal netCashFlow = totalReceived.subtract(totalSpent);

        List<String> recommendations = new ArrayList<>();
        if (totalSpent.compareTo(totalReceived) > 0) {
            recommendations.add("Your expenses exceed your incoming deposits. Consider trimming discretionary transfers.");
            recommendations.add("Set up an automatic 10% monthly savings goal.");
        } else {
            recommendations.add("Great financial discipline! Your net cash flow is positive (+$" + netCashFlow.setScale(2, RoundingMode.HALF_UP) + ").");
            recommendations.add("Consider opening a High-Yield Fixed Deposit account with 4.75% APY.");
        }

        String score = (netCashFlow.compareTo(BigDecimal.ZERO) >= 0) ? "EXCELLENT (85/100)" : "NEEDS_ATTENTION (58/100)";

        return new SpendingInsightResponse(
            customerId,
            totalSpent,
            totalReceived,
            netCashFlow,
            breakdown,
            score,
            recommendations
        );
    }
}
