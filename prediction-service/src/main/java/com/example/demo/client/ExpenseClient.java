package com.example.demo.client;

import com.example.demo.model.ExpenseDTO;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Arrays;
import java.util.List;

@Component
public class ExpenseClient {
    private final RestTemplate restTemplate;
    public ExpenseClient(RestTemplate restTemplate) { this.restTemplate = restTemplate; }
    public List<ExpenseDTO> getExpensesByUserId(Long userId) {
        ExpenseDTO[] response = restTemplate.getForObject("http://expense-service/expenses/user/{userId}", ExpenseDTO[].class, userId);
        return response == null ? List.of() : Arrays.asList(response);
    }
}
