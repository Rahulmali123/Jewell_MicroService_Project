package com.jewell.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.KaragirWork;

public interface KaragirWorkRepository extends JpaRepository<KaragirWork, Long>
{
	List<KaragirWork> findByKaragirId(Long karagirId);
}
