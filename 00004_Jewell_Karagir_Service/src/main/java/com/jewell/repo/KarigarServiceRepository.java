package com.jewell.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.KarigarService;

//KarigarService Repository
public interface KarigarServiceRepository extends JpaRepository<KarigarService, Long> {
	
}
