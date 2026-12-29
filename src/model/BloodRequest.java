package model;

import java.time.LocalDate;
import java.util.UUID;

public record BloodRequest(
    String requestId,
    String patientName,
    BloodGroup requiredGroup,
    int units,
    Location location,
    String hospital,
    String contactNumber,
    LocalDate neededBy,
    Status status
) {

    public enum Status {
        OPEN,
        FULFILLED,
        CANCELLED
    }

    public BloodRequest {

        if (requestId == null || requestId.isBlank()) {
            requestId = UUID.randomUUID()
                .toString()
                .substring(0, 8)
                .toUpperCase();
        }

        if (patientName == null || patientName.isBlank()
                || hospital == null || hospital.isBlank()) {

            throw new IllegalArgumentException(
                "Patient name and hospital are required."
            );
        }

        if (units < 1 || units > 10) {
            throw new IllegalArgumentException(
                "Units must be between 1 and 10."
            );
        }

        if (contactNumber == null ||
            !contactNumber.trim().matches("[6-9][0-9]{9}")) {

            throw new IllegalArgumentException(
                "Invalid contact number."
            );
        }

        if (neededBy == null ||
            neededBy.isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                "Required date must be today or later."
            );
        }

        if (requiredGroup == null ||
            location == null ||
            status == null) {

            throw new IllegalArgumentException(
                "Required fields cannot be null."
            );
        }

        patientName = patientName.trim();
        hospital = hospital.trim();
        contactNumber = contactNumber.trim();
    }

    public BloodRequest withStatus(Status newStatus) {
        return new BloodRequest(
            requestId,
            patientName,
            requiredGroup,
            units,
            location,
            hospital,
            contactNumber,
            neededBy,
            newStatus
        );
    }
}