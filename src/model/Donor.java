package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

public final class Donor {

    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 65;
    public static final int MIN_DONATION_GAP_DAYS = 90;

    private final DonorId id;
    private final String name;
    private final int age;
    private final BloodGroup bloodGroup;
    private final PhoneNumber phone;
    private final Location location;
    private final LocalDate lastDonationDate;
    private final boolean available;

    public Donor(
            DonorId id,
            String name,
            int age,
            BloodGroup bloodGroup,
            PhoneNumber phone,
            Location location,
            LocalDate lastDonationDate,
            boolean available) {

        this.id = Objects.requireNonNull(id);
        this.bloodGroup = Objects.requireNonNull(bloodGroup);
        this.phone = Objects.requireNonNull(phone);
        this.location = Objects.requireNonNull(location);

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (age < MIN_AGE || age > MAX_AGE) {
            throw new IllegalArgumentException(
                "Age must be between 18 and 65."
            );
        }

        if (lastDonationDate != null &&
                lastDonationDate.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Donation date cannot be in the future."
            );
        }

        this.name = name.trim();
        this.age = age;
        this.lastDonationDate = lastDonationDate;
        this.available = available;
    }

    public DonorId getDonorId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public PhoneNumber getPhoneNumber() {
        return phone;
    }

    public Location getLocation() {
        return location;
    }

    public LocalDate getLastDonationDate() {
        return lastDonationDate;
    }

    public boolean isAvailable() {
        return available;
    }

    public boolean canDonateOn(LocalDate date) {

        Objects.requireNonNull(date);

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Date cannot be in the future."
            );
        }

        return available &&
            (lastDonationDate == null ||
             ChronoUnit.DAYS.between(
                 lastDonationDate, date
             ) >= MIN_DONATION_GAP_DAYS);
    }

    public Donor withAvailability(boolean value) {

        return new Donor(
            id, name, age, bloodGroup,
            phone, location, lastDonationDate, value
        );
    }

    public Donor withDonationDate(LocalDate date) {

        if (!canDonateOn(date)) {
            throw new IllegalStateException(
                "Donor is unavailable or not eligible."
            );
        }

        return new Donor(
            id, name, age, bloodGroup,
            phone, location, date, available
        );
    }

    public Donor withContact(
            PhoneNumber newPhone,
            Location newLocation) {

        return new Donor(
            id, name, age, bloodGroup,
            newPhone, newLocation,
            lastDonationDate, available
        );
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) return true;

        if (!(obj instanceof Donor)) return false;

        Donor other = (Donor) obj;

        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {

        return "\nDonor ID: " + id +
            "\nName: " + name +
            "\nAge: " + age +
            "\nBlood Group: " + bloodGroup +
            "\nPhone: " + phone +
            "\nLocation: " + location +
            "\nLast Donation: " +
            (lastDonationDate == null
                ? "Not recorded"
                : lastDonationDate) +
            "\nAvailable: " + available +
            "\nDemo Eligible: " +
            canDonateOn(LocalDate.now());
    }
}
