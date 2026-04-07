package com.project.authenticationservice.repository;

import java.util.Optional;


import org.springframework.data.jpa.repository.JpaRepository;

import com.project.authenticationservice.model.AuthUser;
public interface AuthRepository extends JpaRepository<AuthUser, Long> {

    Optional<AuthUser> findByUsername(String username);
}