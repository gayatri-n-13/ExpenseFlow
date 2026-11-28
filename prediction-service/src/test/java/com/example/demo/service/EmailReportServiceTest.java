package com.example.demo.service;

import com.example.demo.model.MonthlyPrediction;
import com.example.demo.model.PredictionResponse;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailReportServiceTest {
    private static final String RECIPIENT = "maya@example.com";
    private static final String FROM = "aarueedu67@gmail.com";
    private static final String PASSWORD = "test-smtp-password-never-log";

    @Test
    void sendsHtmlForecastFromConfiguredSenderToAuthRecipient() throws Exception {
        JavaMailSenderImpl sender = spy(new JavaMailSenderImpl());
        doNothing().when(sender).send(any(MimeMessage.class));
        EmailReportService service = service(sender, PASSWORD);

        String result = service.send(RECIPIENT, "Maya", prediction());

        assertEquals("Gmail SMTP send completed successfully.", result);
        verify(sender).send(any(MimeMessage.class));
        MimeMessage sentMessage = sender.createMimeMessage();
        // Verify the sent message through an ArgumentCaptor; JavaMailSender sends the message built by the service.
        var captor = org.mockito.ArgumentCaptor.forClass(MimeMessage.class);
        verify(sender).send(captor.capture());
        sentMessage = captor.getValue();
        assertEquals(FROM, sentMessage.getFrom()[0].toString());
        assertEquals(RECIPIENT, sentMessage.getAllRecipients()[0].toString());
        assertEquals("Your ExpenseFlow forecast for 2027", sentMessage.getSubject());
        String html = sentMessage.getContent().toString();
        assertTrue(html.contains("January"));
        assertTrue(html.contains("1234.50"));
        assertTrue(html.contains("forecast is an estimate"));
    }

    @Test
    void sendFailureReturnsUsefulErrorAndRedactsSmtpPassword() {
        JavaMailSender sender = mock(JavaMailSender.class);
        when(sender.createMimeMessage()).thenReturn(new JavaMailSenderImpl().createMimeMessage());
        doThrow(new MailSendException("SMTP authentication failed using " + PASSWORD)).when(sender).send(any(MimeMessage.class));
        EmailReportService service = service(sender, PASSWORD);

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> service.send(RECIPIENT, "Maya", prediction()));

        assertTrue(failure.getMessage().contains("SMTP authentication failed"));
        assertTrue(failure.getMessage().contains("[REDACTED]"));
        assertFalse(failure.getMessage().contains(PASSWORD));
        verify(sender).send(any(MimeMessage.class));
    }

    @Test
    void missingSmtpPasswordFailsWithoutAttemptingToSend() {
        JavaMailSender sender = mock(JavaMailSender.class);
        EmailReportService service = service(sender, "");

        IllegalStateException failure = assertThrows(IllegalStateException.class,
                () -> service.send(RECIPIENT, "Maya", prediction()));

        assertTrue(failure.getMessage().contains("SMTP_PASSWORD"));
        verifyNoInteractions(sender);
    }

    private EmailReportService service(JavaMailSender sender, String password) {
        return new EmailReportService(sender, "smtp.gmail.com", 587,
                "aarueedu67@gmail.com", password, FROM);
    }

    private PredictionResponse prediction() {
        PredictionResponse prediction = new PredictionResponse();
        prediction.setPredictionYear(2027);
        prediction.setPredictedAnnualTotal(1234.5);
        prediction.setMonthlyPredictions(List.of(new MonthlyPrediction(1, "January", 100.25)));
        return prediction;
    }
}
