package com.jewell.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jewell.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long>
{
    Optional<Role> findByName(String name);
}