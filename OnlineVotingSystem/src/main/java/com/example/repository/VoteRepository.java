package com.example.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.Election;
import com.example.model.User;
import com.example.model.Vote;

public interface VoteRepository extends JpaRepository<Vote, Long> {

	Optional<Vote> findByUserAndElection(User user, Election election);
    List<Vote> findByElection(Election election);
    boolean existsByUserAndElection(User user, Election election);
}
