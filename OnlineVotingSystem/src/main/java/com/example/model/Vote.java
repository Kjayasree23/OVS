package com.example.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "votes")
public class Vote {

	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "user_id")
	    private User user;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "candidate_id")
	    private Candidate candidate;

	    @ManyToOne(fetch = FetchType.LAZY)
	    @JoinColumn(name = "election_id")
	    private Election election;

	    @Column(name = "voted_at")
	    private LocalDateTime votedAt;

	    public Vote() {}

	    public Vote(User user, Candidate candidate, Election election) {
	        this.user = user;
	        this.candidate = candidate;
	        this.election = election;
	        this.votedAt = LocalDateTime.now();
	    }

	    // Getters and Setters
	    public Long getId() { return id; }
	    public void setId(Long id) { this.id = id; }

	    public User getUser() { return user; }
	    public void setUser(User user) { this.user = user; }

	    public Candidate getCandidate() { return candidate; }
	    public void setCandidate(Candidate candidate) { this.candidate = candidate; }

	    public Election getElection() { return election; }
	    public void setElection(Election election) { this.election = election; }

	    public LocalDateTime getVotedAt() { return votedAt; }
	    public void setVotedAt(LocalDateTime votedAt) { this.votedAt = votedAt; }
}
