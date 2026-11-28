package com.example.demo.service;

import com.example.demo.client.AuthClient;
import com.example.demo.client.ExpenseClient;
import com.example.demo.model.ExpenseDTO;
import com.example.demo.model.PredictionRecord;
import com.example.demo.model.PredictionResponse;
import com.example.demo.repository.PredictionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

class PredictionServiceTest {
    private static final Long USER_ID = 8L;
    private String registeredEmail = "";
    private final AuthClient authClient = new AuthClient(null) {
        @Override public Map<String, Object> getAuthenticatedProfile(Long id, String token) {
            return Map.of("email", registeredEmail, "username", "user");
        }
    };
    private List<ExpenseDTO> history = List.of();
    private final ExpenseClient expenseClient = new ExpenseClient(null) {
        @Override public List<ExpenseDTO> getExpensesByUserId(Long id) { return history; }
    };
    private final PredictionRepository repository = (PredictionRepository) Proxy.newProxyInstance(
            PredictionRepository.class.getClassLoader(), new Class<?>[]{PredictionRepository.class},
            (proxy, method, args) -> switch (method.getName()) {
                case "findFirstByUserIdOrderByGeneratedAtDesc" -> Optional.empty();
                case "save" -> args[0];
                case "toString" -> "PredictionRepositoryTestDouble";
                default -> throw new UnsupportedOperationException(method.getName());
            });
    private String deliveredTo;
    private final EmailReportService email = new EmailReportService(
            new org.springframework.mail.javamail.JavaMailSenderImpl(), "smtp.gmail.com", 587,
            "sender@example.com", "test-password", "sender@example.com") {
        @Override public String send(String to, String username, PredictionResponse response) {
            deliveredTo = to;
            return "email_accepted_123";
        }
    };
    private final PredictionService service = new PredictionService(expenseClient, authClient, repository, email,
            new ObjectMapper().findAndRegisterModules());

    @Test
    void noExpensesProducesTwelveZeroEstimatesWithoutInventingData() {
        history = List.of();
        PredictionResponse result = service.generate(USER_ID, "Bearer token");

        assertEquals(LocalDate.now().getYear() + 1, result.getPredictionYear());
        assertEquals(12, result.getMonthlyPredictions().size());
        assertTrue(result.getMonthlyPredictions().stream().allMatch(m -> m.getPredictedAmount() == 0));
        assertEquals(0, result.getPredictedAnnualTotal());
        assertEquals("NOT_SENT", result.getEmailDeliveryStatus());
        assertNull(deliveredTo);
    }

    @Test
    void sendsToEmailFromAuthenticatedProfileAndMarksSentAfterAcceptance() {
        registeredEmail = "profile-recipient@example.com";

        PredictionResponse result = service.generate(USER_ID, "Bearer token");

        assertEquals(registeredEmail, deliveredTo);
        assertEquals("SENT", result.getEmailDeliveryStatus());
        assertEquals("email_accepted_123", result.getEmailDeliveryMessage());
    }

    @Test
    void forecastUsesCalendarDistanceToFollowingJanuary() {
        YearMonth first = YearMonth.now().minusMonths(11);
        ArrayList<ExpenseDTO> expenses = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            ExpenseDTO item = new ExpenseDTO();
            item.setUserId(USER_ID); item.setDate(first.plusMonths(i).atDay(1)); item.setAmount(i * 10.0);
            expenses.add(item);
        }
        history = expenses;

        PredictionResponse result = service.generate(USER_ID, "Bearer token");

        int monthsFromFirstToJanuary = (result.getPredictionYear() - first.getYear()) * 12 + 1 - first.getMonthValue();
        assertEquals(monthsFromFirstToJanuary * 10.0,
                result.getMonthlyPredictions().get(0).getPredictedAmount(), 0.01);
    }
}
