package com.infosys.customer_rewards_api.repository;

import com.infosys.customer_rewards_api.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction>
    findByCustomerIdAndTransactionDateBetweenOrderByTransactionDateAsc(
            Long customerId,
            LocalDate startDate,
            LocalDate endDate
    );
}