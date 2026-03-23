package com.jewell.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.Order;

public interface OrderRepository extends JpaRepository<Order, Long> 
{
	
}

