package com.example.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.model.Election;

public interface ElectionRepository extends JpaRepository<Election, Long> {
	 List<Election> findByIsActiveTrue();
	    
	    @Query("SELECT e FROM Election e WHERE e.startDate <= :now AND e.endDate >= :now AND e.isActive = true")
	    List<Election> findActiveElections(LocalDateTime now);
	    
	    @Query("SELECT e FROM Election e WHERE e.endDate < :now")
	    List<Election> findCompletedElections(LocalDateTime now);

}
