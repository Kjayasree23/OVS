package com.example.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByVoterId(String voterId);
    Boolean existsByUsername(String username);
    Boolean existsByEmail(String email);
    Boolean existsByVoterId(String voterId);
}
