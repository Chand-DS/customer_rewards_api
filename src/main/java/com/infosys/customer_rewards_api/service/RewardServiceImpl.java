package com.infosys.customer_rewards_api.service;

import com.infosys.customer_rewards_api.dto.MonthlyReward;
import com.infosys.customer_rewards_api.dto.RewardResponse;
import com.infosys.customer_rewards_api.dto.TransactionReward;
import com.infosys.customer_rewards_api.exception.CustomerNotFoundException;
import com.infosys.customer_rewards_api.model.Customer;
import com.infosys.customer_rewards_api.model.Transaction;
import com.infosys.customer_rewards_api.repository.CustomerRepository;
import com.infosys.customer_rewards_api.repository.TransactionRepository;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
public class RewardServiceImpl implements RewardService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public RewardServiceImpl(
            CustomerRepository customerRepository,
            TransactionRepository transactionRepository) {

        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    public int calculateRewardPoints(double amount) {

        if (!Double.isFinite(amount) || amount < 0) {
            throw new IllegalArgumentException(
                    "Purchase amount must be a valid non-negative number");
        }

        BigDecimal purchaseAmount = BigDecimal.valueOf(amount);

        BigDecimal fifty = BigDecimal.valueOf(50);
        BigDecimal hundred = BigDecimal.valueOf(100);

        if (purchaseAmount.compareTo(hundred) > 0) {

            int pointsAboveHundred = purchaseAmount
                    .subtract(hundred)
                    .setScale(0, RoundingMode.DOWN)
                    .intValueExact() * 2;

            return 50 + pointsAboveHundred;
        }

        if (purchaseAmount.compareTo(fifty) > 0) {

            return purchaseAmount
                    .subtract(fifty)
                    .setScale(0, RoundingMode.DOWN)
                    .intValueExact();
        }

        return 0;
    }

    @Override
    @Async("taskExecutor")
    public CompletableFuture<RewardResponse> getCustomerRewards(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate) {

        validateRequest(customerId, startDate, endDate);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new CustomerNotFoundException(
                                "Customer not found with ID: " + customerId));

        List<Transaction> transactions =
                transactionRepository
                        .findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateAsc(
                                customerId, startDate, endDate);

        Map<YearMonth, List<TransactionReward>> monthlyData =
                new TreeMap<>();

        // Initialize months, including months with zero transactions.
        YearMonth currentMonth = YearMonth.from(startDate);
        YearMonth lastMonth = YearMonth.from(endDate);

        while (!currentMonth.isAfter(lastMonth)) {
            monthlyData.put(currentMonth, new ArrayList<>());
            currentMonth = currentMonth.plusMonths(1);
        }

        int totalPoints = 0;

        for (Transaction transaction : transactions) {

            int points = calculateRewardPoints(
                    transaction.getAmount().doubleValue());

            TransactionReward transactionReward =
                    new TransactionReward(
                            transaction.getId(),
                            transaction.getTransactionDate(),
                            transaction.getAmount(),
                            points
                    );

            YearMonth month =
                    YearMonth.from(transaction.getTransactionDate());

            monthlyData.get(month).add(transactionReward);

            totalPoints += points;
        }

        List<MonthlyReward> monthlyRewards = new ArrayList<>();

        for (Map.Entry<YearMonth,
                List<TransactionReward>> entry : monthlyData.entrySet()) {

            int monthlyPoints = entry.getValue()
                    .stream()
                    .mapToInt(TransactionReward::rewardPoints)
                    .sum();

            monthlyRewards.add(
                    new MonthlyReward(
                            entry.getKey().toString(),
                            monthlyPoints,
                            entry.getValue()
                    )
            );
        }

        RewardResponse response = new RewardResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                startDate,
                endDate,
                transactions.size(),
                totalPoints,
                monthlyRewards
        );

        return CompletableFuture.completedFuture(response);
    }

    private void validateRequest(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate) {

        if (customerId == null || customerId <= 0) {
            throw new IllegalArgumentException(
                    "Customer ID must be positive");
        }

        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException(
                    "Start date and end date are required");
        }

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException(
                    "Start date cannot be after end date");
        }
    }
}