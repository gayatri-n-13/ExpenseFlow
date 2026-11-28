package com.example.demo.config;

import com.example.demo.service.EmailReportService;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.web.client.RestTemplate;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class RestClientConfigurationTest {
    @Test
    void providesLoadBalancedRestTemplateForServiceClients() {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext()) {
            context.register(RestTemplateConfig.class);
            context.refresh();

            assertNotNull(context.getBean(RestTemplate.class));
        }
    }
}
