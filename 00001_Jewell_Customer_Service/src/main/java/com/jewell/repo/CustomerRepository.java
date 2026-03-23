package com.jewell.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.Customer;

//Customer Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
	
	
}

