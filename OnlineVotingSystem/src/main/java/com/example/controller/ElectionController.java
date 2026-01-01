package com.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.model.Candidate;
import com.example.model.Election;
import com.example.repository.CandidateRepository;
import com.example.repository.ElectionRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/elections")
public class ElectionController {

	@Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @GetMapping("/public/active")
    public ResponseEntity<List<Election>> getActiveElections() {
        List<Election> activeElections = electionRepository.findActiveElections(LocalDateTime.now());
        return ResponseEntity.ok(activeElections);
    }

    @GetMapping("/public/all")
    public ResponseEntity<List<Election>> getAllElections() {
        List<Election> elections = electionRepository.findAll();
        return ResponseEntity.ok(elections);
    }

    @GetMapping("/public/{id}")
    public ResponseEntity<Election> getElectionById(@PathVariable Long id) {
        Optional<Election> election = electionRepository.findById(id);
        if (election.isPresent()) {
            return ResponseEntity.ok(election.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/public/{id}/candidates")
    public ResponseEntity<List<Candidate>> getElectionCandidates(@PathVariable Long id) {
        Optional<Election> election = electionRepository.findById(id);
        if (election.isPresent()) {
            List<Candidate> candidates = candidateRepository.findByElection(election.get());
            return ResponseEntity.ok(candidates);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/public/{id}/results")
    public ResponseEntity<List<Candidate>> getElectionResults(@PathVariable Long id) {
        Optional<Election> election = electionRepository.findById(id);
        if (election.isPresent()) {
            // Only show results if election has ended
            if (election.get().getEndDate().isAfter(LocalDateTime.now())) {
                return ResponseEntity.badRequest().build(); // Election still ongoing
            }
            List<Candidate> results = candidateRepository.findByElectionIdOrderByVoteCountDesc(id);
            return ResponseEntity.ok(results);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/completed")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<List<Election>> getCompletedElections() {
        List<Election> completedElections = electionRepository.findCompletedElections(LocalDateTime.now());
        return ResponseEntity.ok(completedElections);
    }
}
