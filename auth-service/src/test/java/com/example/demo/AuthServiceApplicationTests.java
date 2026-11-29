package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "app.jwt.secret=test-only-jwt-signing-secret-32-bytes-min")
class AuthServiceApplicationTests {

	@Test
	void contextLoads() {
	}

}
