package com.oruam.transferengine.shared.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UuidV7Test {

    @BeforeEach
    void resetState() {
        UuidV7.resetForTesting();
    }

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
        UUID uuid = UuidV7.generate(before);
        long after = System.currentTimeMillis();

        long extractedTs = UuidV7.extractTimestamp(uuid);
        assertTrue(extractedTs >= before - 1, "Extracted timestamp should be >= before");
        assertTrue(extractedTs <= after + 1, "Extracted timestamp should be <= after");
    }

    @Test
    void burstGenerationShouldBeMonotonic() {
        long fixedTs = 1700000000000L;
        UUID prev = UuidV7.generate(fixedTs);
        for (int i = 0; i < 100; i++) {
            UUID next = UuidV7.generate(fixedTs);
            assertTrue(next.compareTo(prev) > 0,
                    "UUID v7 should be strictly monotonic within same ms: next > prev");
            prev = next;
        }
    }

    @Test
    void clockRollbackShouldNotBreakMonotonicity() {
        long tsA = 2000000000000L;
        long tsB = 1000000000000L;
        UUID prev = UuidV7.generate(tsA);
        UUID next = UuidV7.generate(tsB);
        assertTrue(next.compareTo(prev) > 0,
                "UUID v7 must remain monotonic even when clock rolls back: next > prev");
    }

    @Test
    void differentTimestampsShouldProduceDifferentTimestamps() {
        UUID uuid1 = UuidV7.generate(1000L);
        UUID uuid2 = UuidV7.generate(2000L);
        assertTrue(UuidV7.extractTimestamp(uuid1) < UuidV7.extractTimestamp(uuid2));
    }
}
