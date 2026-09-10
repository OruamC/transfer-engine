package com.oruam.transferengine.shared.config;

import com.github.f4b6a3.uuid.UuidCreator;

import java.util.UUID;

public final class UuidV7 {

    private UuidV7() {
    }

    public static UUID generate() {
        return UuidCreator.getTimeOrderedEpoch();
    }

    public static long extractTimestamp(UUID uuid) {
        return (uuid.getMostSignificantBits() >>> 16) & 0xFFFFFFFFFFFFL;
    }
}
