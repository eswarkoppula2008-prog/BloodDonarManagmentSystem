package model;

public record Location(String city, String state) {

    public Location {
        if (city == null || city.isBlank()
                || state == null || state.isBlank()) {

            throw new IllegalArgumentException(
                "City and state are required."
            );
        }

        city = city.trim();
        state = state.trim();
    }

    public boolean matches(Location other) {
        return other != null
            && city.equalsIgnoreCase(other.city)
            && state.equalsIgnoreCase(other.state);
    }

    @Override
    public String toString() {
        return city + ", " + state;
    }
}