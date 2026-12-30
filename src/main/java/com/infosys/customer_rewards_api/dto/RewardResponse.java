package com.infosys.customer_rewards_api.dto;

import java.time.LocalDate;
import java.util.List;

public record RewardResponse(
        Long customerId,
        String customerName,
        String email,
        LocalDate startDate,
        LocalDate endDate,
        int totalTransactions,
        int totalRewardPoints,
        List<MonthlyReward> monthlyRewards
) {
}