package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit test for Blood Bridge App.
 */
@SpringBootTest
public class AppTest {

    /**
     * Test application context loads successfully
     */
    @Test
    public void contextLoads() {
        // Test that Spring Boot context loads without errors
        assertTrue(true);
    }

    /**
     * Basic application test
     */
    @Test
    public void testApp() {
        assertTrue(true);
    }
}
