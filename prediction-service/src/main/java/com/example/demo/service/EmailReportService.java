package com.example.demo.service;

import com.example.demo.model.MonthlyPrediction;
import com.example.demo.model.PredictionResponse;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;

@Service
public class EmailReportService {
    private static final Logger logger = LoggerFactory.getLogger(EmailReportService.class);

    private final JavaMailSender mailSender;
    private final String smtpHost;
    private final int smtpPort;
    private final String smtpUsername;
    private final String smtpPassword;
    private final String from;

    public EmailReportService(JavaMailSender mailSender,
                              @Value("${spring.mail.host:smtp.gmail.com}") String smtpHost,
                              @Value("${spring.mail.port:587}") int smtpPort,
                              @Value("${spring.mail.username:}") String smtpUsername,
                              @Value("${spring.mail.password:}") String smtpPassword,
                              @Value("${smtp.from:aarueedu67@gmail.com}") String from) {
        this.mailSender = mailSender;
        this.smtpHost = smtpHost;
        this.smtpPort = smtpPort;
        this.smtpUsername = smtpUsername;
        this.smtpPassword = smtpPassword;
        this.from = from;
    }

    @PostConstruct
    void logConfigurationStatus() {
        logger.info("Gmail SMTP configuration loaded: host={}, port={}, usernameConfigured={}, passwordConfigured={}, fromConfigured={}",
                smtpHost, smtpPort, StringUtils.hasText(smtpUsername),
                StringUtils.hasText(smtpPassword), StringUtils.hasText(from));
        if (!StringUtils.hasText(smtpUsername)) logger.warn("SMTP_USERNAME is not configured.");
        if (!StringUtils.hasText(smtpPassword)) logger.warn("SMTP_PASSWORD is not configured.");
        if (!StringUtils.hasText(from)) logger.warn("SMTP_FROM is not configured.");
    }

    /** Sends the forecast and returns only after JavaMailSender completes successfully. */
    public String send(String recipientEmail, String username, PredictionResponse prediction) {
        if (!StringUtils.hasText(recipientEmail)) {
            throw new IllegalArgumentException("The authenticated user has no registered recipient email address");
        }
        if (!StringUtils.hasText(smtpUsername)) throw new IllegalStateException("SMTP_USERNAME is not configured");
        if (!StringUtils.hasText(smtpPassword)) throw new IllegalStateException("SMTP_PASSWORD is not configured");
        if (!StringUtils.hasText(from)) throw new IllegalStateException("SMTP_FROM is not configured");

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(recipientEmail);
            helper.setSubject("Your ExpenseFlow forecast for " + prediction.getPredictionYear());
            helper.setText(buildHtml(username, prediction), true);
            mailSender.send(message);
            logger.info("Gmail SMTP accepted expense prediction email: predictionYear={}", prediction.getPredictionYear());
            return "Gmail SMTP send completed successfully.";
        } catch (Exception e) {
            String safeMessage = safeErrorText(e.getMessage());
            logger.error("Gmail SMTP email sending failed: exceptionClass={}, message={}",
                    e.getClass().getName(), safeMessage);
            throw new IllegalStateException("Gmail SMTP delivery failed: " + safeMessage, e);
        }
    }

    private String safeErrorText(String value) {
        String safe = value == null ? "(no error details returned)" : value;
        if (StringUtils.hasText(smtpPassword)) safe = safe.replace(smtpPassword, "[REDACTED]");
        safe = safe.replaceAll("(?i)\\bBearer\\s+[^\\s,;]+", "Bearer [REDACTED]");
        safe = safe.replaceAll("\\b[A-Za-z0-9_-]{20,}\\.[A-Za-z0-9_-]{10,}\\.[A-Za-z0-9_-]{10,}\\b", "[REDACTED_TOKEN]");
        safe = safe.replace('\r', ' ').replace('\n', ' ');
        return safe.length() > 1000 ? safe.substring(0, 1000) + "…" : safe;
    }

    private String buildHtml(String username, PredictionResponse prediction) {
        StringBuilder rows = new StringBuilder();
        for (MonthlyPrediction month : prediction.getMonthlyPredictions()) {
            rows.append("<tr><td style='padding:8px;border-bottom:1px solid #e8edf3'>")
                    .append(month.getMonthName()).append("</td><td style='padding:8px;border-bottom:1px solid #e8edf3;text-align:right'>")
                    .append(String.format("%.2f", month.getPredictedAmount())).append("</td></tr>");
        }
        String safeName = escape(username);
        return "<div style='font-family:Arial,sans-serif;color:#263449;max-width:640px;margin:auto'>"
                + "<h2 style='color:#2868e9'>Your ExpenseFlow forecast</h2><p>Hello " + safeName + ",</p>"
                + "<p>Here is your estimated expense forecast for <strong>" + prediction.getPredictionYear() + "</strong>.</p>"
                + "<table style='width:100%;border-collapse:collapse'><thead><tr><th style='text-align:left;padding:8px'>Month</th><th style='text-align:right;padding:8px'>Estimated expense</th></tr></thead><tbody>"
                + rows + "</tbody></table><p style='font-size:18px'><strong>Estimated annual total: "
                + String.format("%.2f", prediction.getPredictedAnnualTotal()) + "</strong></p>"
                + "<p>Method: linear regression fitted to your recorded monthly expense totals. Missing months in the history are treated as zero recorded expense.</p>"
                + "<p style='color:#718096;font-size:13px'>This forecast is an estimate based on historical records and is not a guarantee of future expenses.</p></div>";
    }

    private String escape(String value) {
        if (value == null) return "there";
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
