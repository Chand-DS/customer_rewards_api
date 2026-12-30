package com.infosys.customer_rewards_api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionReward(
        Long transactionId,
        LocalDate transactionDate,
        BigDecimal purchaseAmount,
        int rewardPoints
) {
}