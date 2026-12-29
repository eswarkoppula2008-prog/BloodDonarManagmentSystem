package model;

public enum BloodGroup {

    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-"),
    O_POSITIVE("O+"),
    O_NEGATIVE("O-");

    private final String label;

    BloodGroup(String label) {
        this.label = label;
    }

    public static BloodGroup fromChoice(int choice) {

        if (choice < 1 || choice > values().length) {
            throw new IllegalArgumentException(
                "Choose blood group between 1 and 8."
            );
        }

        return values()[choice - 1];
    }

    public static BloodGroup fromLabel(String label) {

        for (BloodGroup group : values()) {

            if (group.label.equalsIgnoreCase(label.trim())) {
                return group;
            }
        }

        throw new IllegalArgumentException(
            "Unknown blood group."
        );
    }

    public boolean canDonateTo(BloodGroup recipient) {

        if (recipient == null) {
            return false;
        }

        return switch (this) {

            case O_NEGATIVE -> true;

            case O_POSITIVE ->
                recipient == O_POSITIVE ||
                recipient == A_POSITIVE ||
                recipient == B_POSITIVE ||
                recipient == AB_POSITIVE;

            case A_NEGATIVE ->
                recipient == A_NEGATIVE ||
                recipient == A_POSITIVE ||
                recipient == AB_NEGATIVE ||
                recipient == AB_POSITIVE;

            case A_POSITIVE ->
                recipient == A_POSITIVE ||
                recipient == AB_POSITIVE;

            case B_NEGATIVE ->
                recipient == B_NEGATIVE ||
                recipient == B_POSITIVE ||
                recipient == AB_NEGATIVE ||
                recipient == AB_POSITIVE;

            case B_POSITIVE ->
                recipient == B_POSITIVE ||
                recipient == AB_POSITIVE;

            case AB_NEGATIVE ->
                recipient == AB_NEGATIVE ||
                recipient == AB_POSITIVE;

            case AB_POSITIVE ->
                recipient == AB_POSITIVE;
        };
    }

    @Override
    public String toString() {
        return label;
    }
}
