package com.example.demo.model;

import java.time.Instant;
import java.util.List;

public class PredictionResponse {
    private Long userId;
    private int predictionYear;
    private List<MonthlyPrediction> monthlyPredictions;
    private double predictedAnnualTotal;
    private String algorithmUsed;
    private Instant generatedAt;
    private String emailDeliveryStatus;
    private String emailDeliveryMessage;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getPredictionYear() { return predictionYear; }
    public void setPredictionYear(int predictionYear) { this.predictionYear = predictionYear; }
    public List<MonthlyPrediction> getMonthlyPredictions() { return monthlyPredictions; }
    public void setMonthlyPredictions(List<MonthlyPrediction> monthlyPredictions) { this.monthlyPredictions = monthlyPredictions; }
    public double getPredictedAnnualTotal() { return predictedAnnualTotal; }
    public void setPredictedAnnualTotal(double predictedAnnualTotal) { this.predictedAnnualTotal = predictedAnnualTotal; }
    public String getAlgorithmUsed() { return algorithmUsed; }
    public void setAlgorithmUsed(String algorithmUsed) { this.algorithmUsed = algorithmUsed; }
    public Instant getGeneratedAt() { return generatedAt; }
    public void setGeneratedAt(Instant generatedAt) { this.generatedAt = generatedAt; }
    public String getEmailDeliveryStatus() { return emailDeliveryStatus; }
    public void setEmailDeliveryStatus(String emailDeliveryStatus) { this.emailDeliveryStatus = emailDeliveryStatus; }
    public String getEmailDeliveryMessage() { return emailDeliveryMessage; }
    public void setEmailDeliveryMessage(String emailDeliveryMessage) { this.emailDeliveryMessage = emailDeliveryMessage; }
}
