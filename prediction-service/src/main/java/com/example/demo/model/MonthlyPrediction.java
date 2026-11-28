package com.example.demo.model;

public class MonthlyPrediction {
    private int month;
    private String monthName;
    private double predictedAmount;

    public MonthlyPrediction() {}
    public MonthlyPrediction(int month, String monthName, double predictedAmount) {
        this.month = month; this.monthName = monthName; this.predictedAmount = predictedAmount;
    }
    public int getMonth() { return month; }
    public void setMonth(int month) { this.month = month; }
    public String getMonthName() { return monthName; }
    public void setMonthName(String monthName) { this.monthName = monthName; }
    public double getPredictedAmount() { return predictedAmount; }
    public void setPredictedAmount(double predictedAmount) { this.predictedAmount = predictedAmount; }
}
