package com.example.repository;

import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;

import com.example.model.Candidate;
import com.example.model.Election;

public interface CandidateRepository extends JpaRepository<Candidate, Long> {

	List<Candidate> findByElection(Election election);
    List<Candidate> findByElectionIdOrderByVoteCountDesc(Long electionId);
}
