package com.spring;

import com.spring.service.OpenAIService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
public class FinalDiagnosticTest {

    @Autowired
    private OpenAIService openAIService;

    @Test
    void testEndpointResolution() {
        try {
            String response = openAIService.askAnything("Hello", "diagnostic-test");
            assertNotNull(response);
        } catch (Exception e) {
            String message = e.getMessage();
            System.out.println("[DEBUG_LOG] AI call result: " + message);
            // If we get 401, it means the path is correct (otherwise we'd get 404)
            assertTrue(message.contains("401") || message.contains("200"), "Expected 401 or 200, but got: " + message);
        }
    }
}
