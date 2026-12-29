package model;

import java.util.concurrent.atomic.AtomicInteger;

public record DonorId(String value) {

    private static final AtomicInteger COUNTER =
            new AtomicInteger(1000);

    public DonorId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                "Donor ID cannot be empty."
            );
        }
    }

    public static DonorId generate() {
        return new DonorId(
            "DNR" + COUNTER.incrementAndGet()
        );
    }

    public static DonorId parse(String value) {
        if (value == null ||
                !value.trim().matches("DNR[0-9]+")) {
            throw new IllegalArgumentException(
                "Invalid Donor ID. Example: DNR1001"
            );
        }

        return new DonorId(value.trim().toUpperCase());
    }

    @Override
    public String toString() {
        return value;
    }
}