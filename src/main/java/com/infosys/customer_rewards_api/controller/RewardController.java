package com.infosys.customer_rewards_api.controller;

import com.infosys.customer_rewards_api.dto.RewardResponse;
import com.infosys.customer_rewards_api.service.RewardService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/customers")
public class RewardController {

    private final RewardService rewardService;

    public RewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/{customerId}/rewards")
    public CompletableFuture<ResponseEntity<RewardResponse>>
    getCustomerRewards(

            @PathVariable Long customerId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return rewardService
                .getCustomerRewards(customerId, startDate, endDate)
                .thenApply(ResponseEntity::ok);
    }
}