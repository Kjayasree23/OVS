package com.example.controller;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.example.dto.MessageResponse;
import com.example.dto.VoteRequest;
import com.example.model.Candidate;
import com.example.model.Election;
import com.example.model.User;
import com.example.model.Vote;
import com.example.repository.CandidateRepository;
import com.example.repository.ElectionRepository;
import com.example.repository.UserRepository;
import com.example.repository.VoteRepository;
import com.example.security.UserDetailsImpl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/voting")
public class VotingController {

	@Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private ElectionRepository electionRepository;

    @PostMapping("/vote")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> castVote(@Valid @RequestBody VoteRequest voteRequest, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Optional<User> userOpt = userRepository.findById(userDetails.getId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
        }

        User user = userOpt.get();
        
        Optional<Election> electionOpt = electionRepository.findById(voteRequest.getElectionId());
        if (!electionOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Election not found!"));
        }

        Election election = electionOpt.get();
        
        // Check if election is active and within time bounds
        LocalDateTime now = LocalDateTime.now();
        if (!election.isActive() || now.isBefore(election.getStartDate()) || now.isAfter(election.getEndDate())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Election is not active or not within voting period!"));
        }

        // Check if user has already voted in this election
        if (voteRepository.existsByUserAndElection(user, election)) {
            return ResponseEntity.badRequest().body(new MessageResponse("You have already voted in this election!"));
        }

        Optional<Candidate> candidateOpt = candidateRepository.findById(voteRequest.getCandidateId());
        if (!candidateOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("Candidate not found!"));
        }

        Candidate candidate = candidateOpt.get();
        
        // Verify candidate belongs to the election
        if (!candidate.getElection().getId().equals(election.getId())) {
            return ResponseEntity.badRequest().body(new MessageResponse("Candidate does not belong to this election!"));
        }

        // Create and save vote
        Vote vote = new Vote(user, candidate, election);
        voteRepository.save(vote);

        // Update candidate vote count
        candidate.setVoteCount(candidate.getVoteCount() + 1);
        candidateRepository.save(candidate);

        // Mark user as voted
        user.setHasVoted(true);
        userRepository.save(user);

        return ResponseEntity.ok(new MessageResponse("Vote cast successfully!"));
    }

    @GetMapping("/my-votes")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> getMyVotes(Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Optional<User> userOpt = userRepository.findById(userDetails.getId());
        if (!userOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("User not found!"));
        }

        User user = userOpt.get();
        List<Vote> votes = voteRepository.findByElection(null); // This would need a custom query
        
        return ResponseEntity.ok(votes);
    }

    @GetMapping("/can-vote/{electionId}")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<?> canVoteInElection(@PathVariable Long electionId, Authentication authentication) {
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        
        Optional<User> userOpt = userRepository.findById(userDetails.getId());
        Optional<Election> electionOpt = electionRepository.findById(electionId);
        
        if (!userOpt.isPresent() || !electionOpt.isPresent()) {
            return ResponseEntity.badRequest().body(new MessageResponse("User or Election not found!"));
        }

        boolean canVote = !voteRepository.existsByUserAndElection(userOpt.get(), electionOpt.get());
        
        return ResponseEntity.ok(new MessageResponse(canVote ? "Can vote" : "Already voted"));
    }
	
}
