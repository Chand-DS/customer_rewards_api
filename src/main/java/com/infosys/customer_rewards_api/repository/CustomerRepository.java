package com.infosys.customer_rewards_api.repository;

import com.infosys.customer_rewards_api.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository
        extends JpaRepository<Customer, Long> {
}