package model;

public record PhoneNumber(String value) {

    public PhoneNumber {
        if (value == null ||
            !value.trim().matches("[6-9][0-9]{9}")) {

            throw new IllegalArgumentException(
                "Enter a valid 10-digit Indian mobile number."
            );
        }

        value = value.trim();
    }

    @Override
    public String toString() {
        return value;
    }
}