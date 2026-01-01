package com.example.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.example.dto.MessageResponse;
import com.example.model.Candidate;
import com.example.model.Election;
import com.example.model.User;
import com.example.model.Vote;
import com.example.repository.CandidateRepository;
import com.example.repository.ElectionRepository;
import com.example.repository.UserRepository;
import com.example.repository.VoteRepository;

import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

	@Autowired
    private ElectionRepository electionRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VoteRepository voteRepository;

    // Election Management
    @PostMapping("/elections")
    public ResponseEntity<?> createElection(@Valid @RequestBody Election election) {
        Election savedElection = electionRepository.save(election);
        return ResponseEntity.ok(savedElection);
    }

    @PutMapping("/elections/{id}")
    public ResponseEntity<?> updateElection(@PathVariable Long id, @Valid @RequestBody Election electionDetails) {
        Optional<Election> electionOpt = electionRepository.findById(id);
        if (!electionOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Election not found!"));
        }

        Election election = electionOpt.get();
        election.setTitle(electionDetails.getTitle());
        election.setDescription(electionDetails.getDescription());
        election.setStartDate(electionDetails.getStartDate());
        election.setEndDate(electionDetails.getEndDate());
        election.setActive(electionDetails.isActive());

        Election updatedElection = electionRepository.save(election);
        return ResponseEntity.ok(updatedElection);
    }

    @DeleteMapping("/elections/{id}")
    public ResponseEntity<?> deleteElection(@PathVariable Long id) {
        Optional<Election> electionOpt = electionRepository.findById(id);
        if (!electionOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Election not found!"));
        }

        electionRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Election deleted successfully!"));
    }

    // Candidate Management
    @PostMapping("/elections/{electionId}/candidates")
    public ResponseEntity<?> addCandidate(@PathVariable Long electionId, @Valid @RequestBody Candidate candidate) {
        Optional<Election> electionOpt = electionRepository.findById(electionId);
        if (!electionOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Election not found!"));
        }

        candidate.setElection(electionOpt.get());
        Candidate savedCandidate = candidateRepository.save(candidate);
        return ResponseEntity.ok(savedCandidate);
    }

    @PutMapping("/candidates/{id}")
    public ResponseEntity<?> updateCandidate(@PathVariable Long id, @Valid @RequestBody Candidate candidateDetails) {
        Optional<Candidate> candidateOpt = candidateRepository.findById(id);
        if (!candidateOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Candidate not found!"));
        }

        Candidate candidate = candidateOpt.get();
        candidate.setName(candidateDetails.getName());
        candidate.setParty(candidateDetails.getParty());
        candidate.setDescription(candidateDetails.getDescription());

        Candidate updatedCandidate = candidateRepository.save(candidate);
        return ResponseEntity.ok(updatedCandidate);
    }

    @DeleteMapping("/candidates/{id}")
    public ResponseEntity<?> deleteCandidate(@PathVariable Long id) {
        Optional<Candidate> candidateOpt = candidateRepository.findById(id);
        if (!candidateOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Candidate not found!"));
        }

        candidateRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("Candidate deleted successfully!"));
    }

    // User Management
    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userRepository.findAll();
        return ResponseEntity.ok(users);
    }

    @GetMapping("/users/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        Optional<User> user = userRepository.findById(id);
        if (user.isPresent()) {
            return ResponseEntity.ok(user.get());
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/users/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (!userOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
        }

        userRepository.deleteById(id);
        return ResponseEntity.ok(new MessageResponse("User deleted successfully!"));
    }

    // Voting Statistics
    @GetMapping("/elections/{id}/votes")
    public ResponseEntity<List<Vote>> getElectionVotes(@PathVariable Long id) {
        Optional<Election> electionOpt = electionRepository.findById(id);
        if (!electionOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        List<Vote> votes = voteRepository.findByElection(electionOpt.get());
        return ResponseEntity.ok(votes);
    }

    @GetMapping("/statistics/total-users")
    public ResponseEntity<Long> getTotalUsers() {
        long count = userRepository.count();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/statistics/total-elections")
    public ResponseEntity<Long> getTotalElections() {
        long count = electionRepository.count();
        return ResponseEntity.ok(count);
    }

    @GetMapping("/statistics/total-votes")
    public ResponseEntity<Long> getTotalVotes() {
        long count = voteRepository.count();
        return ResponseEntity.ok(count);
    }
}
