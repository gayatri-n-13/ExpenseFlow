package com.example.demo.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "prediction_record")
public class PredictionRecord {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long predictionId;
    @Column(nullable = false, unique = true)
    private Long userId;
    @Column(nullable = false)
    private Instant generatedAt;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String responseJson;

    public Long getPredictionId() { return predictionId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public String getResponseJson() { return responseJson; }
    public void setResponseJson(String responseJson) { this.responseJson = responseJson; }
}
