package com.example.demo.repository;

import com.example.demo.model.PredictionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PredictionRepository extends JpaRepository<PredictionRecord, Long> {
    Optional<PredictionRecord> findFirstByUserIdOrderByGeneratedAtDesc(Long userId);
}
