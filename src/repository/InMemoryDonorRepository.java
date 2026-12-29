package repository;

import model.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class InMemoryDonorRepository
        implements DonorRepository {

    private final ConcurrentMap<DonorId, Donor> donors =
        new ConcurrentHashMap<>();

    @Override
    public void add(Donor donor) {

        Objects.requireNonNull(donor);

        if (donors.putIfAbsent(
                donor.getDonorId(), donor) != null) {

            throw new IllegalArgumentException(
                "Donor ID already exists."
            );
        }
    }

    @Override
    public Optional<Donor> findById(DonorId id) {
        return Optional.ofNullable(donors.get(id));
    }

    @Override
    public List<Donor> findAll() {
        return List.copyOf(donors.values());
    }

    @Override
    public void update(Donor donor) {

        Objects.requireNonNull(donor);

        if (donors.replace(
                donor.getDonorId(), donor) == null) {

            throw new IllegalArgumentException(
                "Donor does not exist."
            );
        }
    }

    @Override
    public boolean delete(DonorId id) {
        return donors.remove(id) != null;
    }
}