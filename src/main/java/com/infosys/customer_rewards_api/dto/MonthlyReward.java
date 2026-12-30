package com.infosys.customer_rewards_api.dto;

import java.util.List;

public record MonthlyReward(
        String month,
        int totalPoints,
        List<TransactionReward> transactions
) {
}