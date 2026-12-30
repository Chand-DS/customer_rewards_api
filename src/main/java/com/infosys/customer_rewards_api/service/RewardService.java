package com.infosys.customer_rewards_api.service;

import com.infosys.customer_rewards_api.dto.RewardResponse;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

public interface RewardService {

    CompletableFuture<RewardResponse> getCustomerRewards(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );

    int calculateRewardPoints(double amount);
}