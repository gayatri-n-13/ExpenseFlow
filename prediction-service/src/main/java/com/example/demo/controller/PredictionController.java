package com.example.demo.controller;

import com.example.demo.model.PredictionResponse;
import com.example.demo.service.PredictionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;

@RestController
@RequestMapping("/predictions")
public class PredictionController {
    private final PredictionService predictionService;
    public PredictionController(PredictionService predictionService) { this.predictionService = predictionService; }

    @PostMapping("/user/{userId}")
    public ResponseEntity<?> generate(@PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (userId == null || userId <= 0) return ResponseEntity.badRequest().body("userId must be a positive number");
        if (authorization == null || !authorization.startsWith("Bearer ")) return ResponseEntity.status(401).body("A valid bearer token is required");
        try { return ResponseEntity.ok(predictionService.generate(userId, authorization)); }
        catch (HttpClientErrorException e) { return ResponseEntity.status(e.getStatusCode()).body("Unable to verify the authenticated user"); }
        catch (Exception e) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Prediction could not be generated because a dependent service is unavailable or returned invalid data"); }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<?> latest(@PathVariable Long userId,
            @RequestHeader(value = "Authorization", required = false) String authorization) {
        if (userId == null || userId <= 0) return ResponseEntity.badRequest().body("userId must be a positive number");
        if (authorization == null || !authorization.startsWith("Bearer ")) return ResponseEntity.status(401).body("A valid bearer token is required");
        try {
            PredictionResponse response = predictionService.latest(userId, authorization);
            return response == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(response);
        } catch (HttpClientErrorException e) { return ResponseEntity.status(e.getStatusCode()).body("Unable to verify the authenticated user"); }
        catch (Exception e) { return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body("Prediction could not be retrieved because the auth service is unavailable"); }
    }
}
