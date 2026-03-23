package com.jewell.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.Inventory;

//Inventory Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> 
{
	 Optional<Inventory> findByProductId(Long productId);
}

