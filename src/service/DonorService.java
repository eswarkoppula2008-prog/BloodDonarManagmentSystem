package service;

import model.*;
import repository.DonorRepository;
import exception.DonorNotFoundException;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class DonorService {

    @FunctionalInterface
    public interface SearchPolicy {

        boolean matches(
            Donor donor,
            BloodGroup required,
            Location location,
            LocalDate date
        );
    }

    private final DonorRepository repository;
    private final SearchPolicy policy;

    private final List<BloodRequest> requests =
        new CopyOnWriteArrayList<>();

    public DonorService(DonorRepository repository) {

        this(
            repository,
            (donor, group, location, date) ->
                donor.getBloodGroup() == group
                && donor.getLocation().matches(location)
                && donor.canDonateOn(date)
        );
    }

    public DonorService(
            DonorRepository repository,
            SearchPolicy policy) {

        this.repository = Objects.requireNonNull(repository);
        this.policy = Objects.requireNonNull(policy);
    }

    public Donor registerDonor(
            String name,
            int age,
            BloodGroup group,
            PhoneNumber phone,
            Location location) {

        Donor donor = new Donor(
            DonorId.generate(),
            name,
            age,
            group,
            phone,
            location,
            null,
            true
        );

        repository.add(donor);

        return donor;
    }

    public List<Donor> getAllDonors() {
        return repository.findAll();
    }

    public Donor getDonor(DonorId id) {

        return repository.findById(id)
            .orElseThrow(() ->
                new DonorNotFoundException("Donor not found.")
            );
    }

    public List<Donor> searchByBloodGroup(
            BloodGroup group) {

        return repository.findAll()
            .stream()
            .filter(d -> d.getBloodGroup() == group)
            .toList();
    }

    public List<Donor> searchByLocation(
            Location location) {

        return repository.findAll()
            .stream()
            .filter(d -> d.getLocation().matches(location))
            .toList();
    }

    public List<Donor> searchEligible(
            BloodGroup group,
            Location location,
            LocalDate date) {

        Objects.requireNonNull(date);

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Date cannot be in the future."
            );
        }

        return repository.findAll()
            .stream()
            .filter(d -> policy.matches(
                d, group, location, date
            ))
            .toList();
    }

    public List<Donor> findCompatibleDonors(
            BloodGroup recipient,
            Location location,
            LocalDate date) {

        Objects.requireNonNull(recipient);
        Objects.requireNonNull(location);
        Objects.requireNonNull(date);

        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                "Date cannot be in the future."
            );
        }

        return repository.findAll()
            .stream()
            .filter(d ->
                d.getLocation().matches(location)
                && d.getBloodGroup().canDonateTo(recipient)
                && d.canDonateOn(date)
            )
            .toList();
    }

    public void updateAvailability(
            DonorId id,
            boolean available) {

        Donor donor = getDonor(id);

        repository.update(
            donor.withAvailability(available)
        );
    }

    public void updateContact(
            DonorId id,
            PhoneNumber phone,
            Location location) {

        Donor donor = getDonor(id);

        repository.update(
            donor.withContact(phone, location)
        );
    }

    public void recordDonation(
            DonorId id,
            LocalDate date) {

        Donor donor = getDonor(id);

        repository.update(
            donor.withDonationDate(date)
        );
    }

    public void deleteDonor(DonorId id) {

        if (!repository.delete(id)) {
            throw new DonorNotFoundException(
                "Donor not found."
            );
        }
    }

    public BloodRequest createRequest(
            String patient,
            BloodGroup group,
            int units,
            Location location,
            String hospital,
            String phone,
            LocalDate date) {

        BloodRequest request = new BloodRequest(
            null,
            patient,
            group,
            units,
            location,
            hospital,
            phone,
            date,
            BloodRequest.Status.OPEN
        );

        requests.add(request);

        return request;
    }

    public List<BloodRequest> getRequests() {
        return List.copyOf(requests);
    }

    public void updateRequestStatus(
            String id,
            BloodRequest.Status status) {

        Objects.requireNonNull(status);

        for (int i = 0; i < requests.size(); i++) {

            BloodRequest request = requests.get(i);

            if (request.requestId().equalsIgnoreCase(id)) {

                requests.set(
                    i,
                    request.withStatus(status)
                );

                return;
            }
        }

        throw new IllegalArgumentException(
            "Blood request ID not found."
        );
    }

    public long countAvailable() {

        return repository.findAll()
            .stream()
            .filter(Donor::isAvailable)
            .count();
    }

    public Map<BloodGroup, Long> groupSummary() {

        Map<BloodGroup, Long> summary =
            new EnumMap<>(BloodGroup.class);

        for (BloodGroup group : BloodGroup.values()) {
            summary.put(group, 0L);
        }

        for (Donor donor : repository.findAll()) {

            BloodGroup group = donor.getBloodGroup();

            summary.put(
                group,
                summary.get(group) + 1L
            );
        }

        return summary;
    }
}
