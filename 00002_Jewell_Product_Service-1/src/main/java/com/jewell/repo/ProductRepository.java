package com.jewell.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.Product;

//Product Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
	
}
