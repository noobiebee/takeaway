package com.example.takeaway.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PortConfigValidatorTest {

    @Test
    void acceptsValidPort() {
        assertEquals(8080, new PortConfigValidator(8080).getPort());
    }

    @Test
    void rejectsZeroPort() {
        assertThrows(IllegalStateException.class, () -> new PortConfigValidator(0));
    }

    @Test
    void rejectsPortAboveRange() {
        assertThrows(IllegalStateException.class, () -> new PortConfigValidator(70000));
    }
}
