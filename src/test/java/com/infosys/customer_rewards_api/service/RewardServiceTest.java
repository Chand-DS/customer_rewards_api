package com.infosys.customer_rewards_api.service;

import com.infosys.customer_rewards_api.dto.RewardResponse;
import com.infosys.customer_rewards_api.exception.CustomerNotFoundException;
import com.infosys.customer_rewards_api.model.Customer;
import com.infosys.customer_rewards_api.model.Transaction;
import com.infosys.customer_rewards_api.repository.CustomerRepository;
import com.infosys.customer_rewards_api.repository.TransactionRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RewardServiceTest {

    private CustomerRepository customerRepository;
    private TransactionRepository transactionRepository;
    private RewardServiceImpl rewardService;

    @BeforeEach
    void setUp() {

        customerRepository = mock(CustomerRepository.class);
        transactionRepository = mock(TransactionRepository.class);

        rewardService = new RewardServiceImpl(
                customerRepository,
                transactionRepository
        );
    }

    @Test
    void shouldReturnZeroPointsBelow50() {
        assertEquals(0, rewardService.calculateRewardPoints(40));
    }

    @Test
    void shouldReturnZeroPointsAt50() {
        assertEquals(0, rewardService.calculateRewardPoints(50));
    }

    @Test
    void shouldCalculatePointsBetween50And100() {
        assertEquals(25, rewardService.calculateRewardPoints(75));
    }

    @Test
    void shouldCalculate50PointsAt100() {
        assertEquals(50, rewardService.calculateRewardPoints(100));
    }

    @Test
    void shouldCalculate90PointsAt120() {
        assertEquals(90, rewardService.calculateRewardPoints(120));
    }

    @Test
    void shouldCalculate250PointsAt200() {
        assertEquals(250, rewardService.calculateRewardPoints(200));
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> rewardService.calculateRewardPoints(-10)
        );
    }

    @Test
    void shouldRejectNaNAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> rewardService.calculateRewardPoints(Double.NaN)
        );
    }

    @Test
    void shouldCalculateCustomerMonthlyRewards() {

        Customer customer = new Customer(
                "Rahul Sharma",
                "rahul@example.com"
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        Transaction transaction1 = new Transaction(
                customer,
                new BigDecimal("120.00"),
                LocalDate.of(2026, 10, 5)
        );

        Transaction transaction2 = new Transaction(
                customer,
                new BigDecimal("75.00"),
                LocalDate.of(2026, 10, 15)
        );

        List<Transaction> transactions =
                Arrays.asList(transaction1, transaction2);

        when(transactionRepository
                .findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateAsc(
                        eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(transactions);

        RewardResponse response = rewardService.getCustomerRewards(
                1L,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 10, 31)
        ).join();

        assertEquals("Rahul Sharma", response.customerName());
        assertEquals(2, response.totalTransactions());
        assertEquals(115, response.totalRewardPoints());
        assertEquals(1, response.monthlyRewards().size());
        assertEquals(115,
                response.monthlyRewards().get(0).totalPoints());
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

//        assertThrows(
//                CompletionException.class,
//                () -> rewardService.getCustomerRewards(
//                        99L,
//                        LocalDate.of(2026, 10, 1),
//                        LocalDate.of(2026, 10, 31)
//                ).join()
//        );
        assertThrows(CustomerNotFoundException.class, () -> {
            rewardService.getCustomerRewards(99L, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31));
        });
    }

    @Test
    void shouldRejectInvalidDateRange() {

        assertThrows(
                IllegalArgumentException.class,
                () -> rewardService.getCustomerRewards(
                        1L,
                        LocalDate.of(2026, 12, 31),
                        LocalDate.of(2026, 10, 1)
                )
        );
    }
}