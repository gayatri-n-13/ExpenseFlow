package com.example.demo.service;

import com.example.demo.client.AuthClient;
import com.example.demo.client.ExpenseClient;
import com.example.demo.model.*;
import com.example.demo.repository.PredictionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class PredictionService {
    private static final Logger logger = LoggerFactory.getLogger(PredictionService.class);
    private static final String ALGORITHM = "Ordinary least-squares linear regression on monthly expense totals";
    private final ExpenseClient expenseClient;
    private final AuthClient authClient;
    private final PredictionRepository repository;
    private final EmailReportService emailReportService;
    private final ObjectMapper objectMapper;

    public PredictionService(ExpenseClient expenseClient, AuthClient authClient,
                             PredictionRepository repository, EmailReportService emailReportService,
                             ObjectMapper objectMapper) {
        this.expenseClient = expenseClient; this.authClient = authClient; this.repository = repository;
        this.emailReportService = emailReportService; this.objectMapper = objectMapper;
    }

    @Transactional
    public PredictionResponse generate(Long userId, String bearerToken) {
        Map<String, Object> profile = authClient.getAuthenticatedProfile(userId, bearerToken);
        List<ExpenseDTO> expenses = expenseClient.getExpensesByUserId(userId);
        PredictionResponse result = forecast(userId, expenses);
        String email = Objects.toString(profile.get("email"), "").trim();
        if (email.isEmpty()) {
            result.setEmailDeliveryStatus("NOT_SENT");
            result.setEmailDeliveryMessage("No registered email address is available for this account.");
        } else {
            try {
                String providerMessage = emailReportService.send(email, Objects.toString(profile.get("username"), "there"), result);
                result.setEmailDeliveryStatus("SENT");
                result.setEmailDeliveryMessage(providerMessage);
            } catch (Exception e) {
                logger.warn("Forecast email delivery failed: exceptionClass={}", e.getClass().getName());
                result.setEmailDeliveryStatus("FAILED");
                result.setEmailDeliveryMessage(e.getMessage() == null
                        ? "Gmail SMTP did not confirm report delivery."
                        : "Prediction generated, but Gmail SMTP delivery failed: " + e.getMessage());
            }
        }
        save(result);
        return result;
    }

    public PredictionResponse latest(Long userId, String bearerToken) {
        authClient.getAuthenticatedProfile(userId, bearerToken);
        return repository.findFirstByUserIdOrderByGeneratedAtDesc(userId)
                .map(record -> deserialize(record.getResponseJson()))
                .orElse(null);
    }

    private PredictionResponse forecast(Long userId, List<ExpenseDTO> expenses) {
        int thisYear = LocalDate.now().getYear();
        YearMonth currentMonth = YearMonth.now();
        int currentIndex = currentMonth.getYear() * 12 + currentMonth.getMonthValue() - 1;
        Map<Integer, Double> totals = new HashMap<>();
        for (ExpenseDTO expense : expenses) {
            if (expense.getDate() == null || expense.getDate().isAfter(currentMonth.atEndOfMonth())
                    || expense.getAmount() == null || !Double.isFinite(expense.getAmount())) continue;
            int monthIndex = expense.getDate().getYear() * 12 + expense.getDate().getMonthValue() - 1;
            totals.merge(monthIndex, expense.getAmount(), Double::sum);
        }

        List<Double> history = new ArrayList<>();
        int firstMonthIndex = totals.keySet().stream().mapToInt(Integer::intValue).min().orElse(currentIndex);
        for (int i = firstMonthIndex; i <= currentIndex; i++) history.add(totals.getOrDefault(i, 0.0));

        int predictionYear = thisYear + 1;
        List<MonthlyPrediction> predictions = new ArrayList<>(12);
        double annual = 0;
        for (int month = 1; month <= 12; month++) {
            int targetMonthIndex = predictionYear * 12 + month - 1;
            double estimate = estimate(history, targetMonthIndex - firstMonthIndex);
            estimate = round(Math.max(0, estimate));
            annual += estimate;
            predictions.add(new MonthlyPrediction(month,
                    YearMonth.of(predictionYear, month).getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH), estimate));
        }
        PredictionResponse response = new PredictionResponse();
        response.setUserId(userId); response.setPredictionYear(predictionYear);
        response.setMonthlyPredictions(predictions); response.setPredictedAnnualTotal(round(annual));
        response.setAlgorithmUsed(history.isEmpty() || history.stream().allMatch(v -> v == 0)
                ? ALGORITHM + " (no recorded expenses; zero estimates)"
                : history.size() < 2 ? "Historical monthly average (insufficient history for regression)" : ALGORITHM);
        response.setGeneratedAt(Instant.now());
        return response;
    }

    // Fit y = intercept + slope*x to one observation per calendar month. Empty months are zero.
    private double estimate(List<Double> values, int futureX) {
        if (values.isEmpty()) return 0;
        if (values.size() == 1) return values.get(0);
        double meanX = (values.size() - 1) / 2.0;
        double meanY = values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double numerator = 0, denominator = 0;
        for (int i = 0; i < values.size(); i++) {
            numerator += (i - meanX) * (values.get(i) - meanY);
            denominator += (i - meanX) * (i - meanX);
        }
        double slope = denominator == 0 ? 0 : numerator / denominator;
        return meanY + slope * (futureX - meanX);
    }

    private double round(double value) { return Math.round(value * 100.0) / 100.0; }

    private void save(PredictionResponse response) {
        try {
            PredictionRecord record = repository.findFirstByUserIdOrderByGeneratedAtDesc(response.getUserId())
                    .orElseGet(PredictionRecord::new);
            record.setUserId(response.getUserId()); record.setGeneratedAt(response.getGeneratedAt());
            record.setResponseJson(objectMapper.writeValueAsString(response)); repository.save(record);
        } catch (Exception e) { throw new IllegalStateException("Could not save generated prediction", e); }
    }

    private PredictionResponse deserialize(String json) {
        try { return objectMapper.readValue(json, PredictionResponse.class); }
        catch (Exception e) { throw new IllegalStateException("Saved prediction is unreadable", e); }
    }
}
