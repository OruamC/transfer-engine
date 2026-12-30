package com.oruam.transferengine.shared.config;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UuidV7Test {

    @Test
    void versionBitsShouldBe0111() {
        UUID uuid = UuidV7.generate();
        int version = (uuid.version());
        assertEquals(7, version);
    }

    @Test
    void variantBitsShouldBe10() {
        UUID uuid = UuidV7.generate();
        int variant = uuid.variant();
        assertEquals(2, variant);
    }

    @Test
    void timestampShouldBeCoherentWithClock() {
        long before = System.currentTimeMillis();
        UUID uuid = UuidV7.generate();
        long after = System.currentTimeMillis();

        long extractedTs = UuidV7.extractTimestamp(uuid);
        assertTrue(extractedTs >= before - 1, "Extracted timestamp should be >= before");
        assertTrue(extractedTs <= after + 1, "Extracted timestamp should be <= after");
    }

    @Test
    void burstGenerationShouldBeMonotonic() {
        UUID prev = UuidV7.generate();
        for (int i = 0; i < 100; i++) {
            UUID next = UuidV7.generate();
            assertTrue(next.compareTo(prev) > 0,
                    "UUID v7 should be strictly monotonic: next > prev");
            prev = next;
        }
    }
}
