package com.oruam.transferengine.shared.config;

import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;

public final class UuidV7 {

    private static final AtomicLong LAST_TIMESTAMP = new AtomicLong(0);
    private static final AtomicLong SUB_MS_COUNTER = new AtomicLong(0);

    private UuidV7() {
    }

    public static UUID generate() {
        return generate(System.currentTimeMillis());
    }

    public static UUID generate(long unixTimeMs) {
        long tsMs = unixTimeMs & 0xFFFFFFFFFFFFL;

        long lastTs = LAST_TIMESTAMP.get();
        long counter;
        if (tsMs > lastTs) {
            LAST_TIMESTAMP.set(tsMs);
            counter = SUB_MS_COUNTER.getAndIncrement() & 0xFFFL;
        } else {
            tsMs = lastTs;
            counter = SUB_MS_COUNTER.incrementAndGet() & 0xFFFL;
            if (counter == 0) {
                tsMs = (lastTs + 1) & 0xFFFFFFFFFFFFL;
                LAST_TIMESTAMP.set(tsMs);
            }
        }

        long tsField = tsMs << 16;
        long verField = 0x7000L;
        long variantField = 0x8000000000000000L;
        long randB = (long) (Math.random() * 0x3FFFFFFFFFFFFFFFL);

        long msb = tsField | verField | counter;
        long lsb = variantField | randB;
        return new UUID(msb, lsb);
    }

    public static long extractTimestamp(UUID uuid) {
        return (uuid.getMostSignificantBits() >>> 16) & 0xFFFFFFFFFFFFL;
    }

    static void resetForTesting() {
        LAST_TIMESTAMP.set(0);
        SUB_MS_COUNTER.set(0);
    }
}
