package com.infosys.customer_rewards_api.controller;

import com.infosys.customer_rewards_api.dto.RewardResponse;
import com.infosys.customer_rewards_api.service.RewardService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Collections;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RewardControllerTest {

    private RewardService rewardService;
    private RewardController rewardController;

    @BeforeEach
    void setUp() {

        rewardService = mock(RewardService.class);

        rewardController = new RewardController(rewardService);
    }

    @Test
    void shouldReturnCustomerRewardsSuccessfully() {

        RewardResponse response = new RewardResponse(
                1L,
                "Rahul Sharma",
                "rahul@example.com",
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 12, 31),
                2,
                115,
                Collections.emptyList()
        );

        when(rewardService.getCustomerRewards(
                1L,
                LocalDate.of(2026, 10, 1),
                LocalDate.of(2026, 12, 31)
        )).thenReturn(CompletableFuture.completedFuture(response));

        CompletableFuture<ResponseEntity<RewardResponse>> result =
                rewardController.getCustomerRewards(
                        1L,
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 12, 31)
                );

        ResponseEntity<RewardResponse> entity = result.join();

        assertEquals(HttpStatus.OK, entity.getStatusCode());
        assertNotNull(entity.getBody());
        assertEquals(115, entity.getBody().totalRewardPoints());

        verify(rewardService, times(1))
                .getCustomerRewards(
                        1L,
                        LocalDate.of(2026, 10, 1),
                        LocalDate.of(2026, 12, 31)
                );
    }
}