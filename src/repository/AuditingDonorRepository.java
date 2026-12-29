package repository;

import model.*;

import java.util.*;
import java.util.function.Consumer;

public class AuditingDonorRepository
        implements DonorRepository {

    private final DonorRepository delegate;
    private final Consumer<String> logger;

    public AuditingDonorRepository(
            DonorRepository delegate,
            Consumer<String> logger) {

        this.delegate = Objects.requireNonNull(delegate);
        this.logger = Objects.requireNonNull(logger);
    }

    @Override
    public void add(Donor donor) {
        delegate.add(donor);

        logger.accept(
            "REGISTERED donor " + donor.getDonorId()
        );
    }

    @Override
    public Optional<Donor> findById(DonorId id) {
        return delegate.findById(id);
    }

    @Override
    public List<Donor> findAll() {
        return delegate.findAll();
    }

    @Override
    public void update(Donor donor) {
        delegate.update(donor);

        logger.accept(
            "UPDATED donor " + donor.getDonorId()
        );
    }

    @Override
    public boolean delete(DonorId id) {

        boolean result = delegate.delete(id);

        if (result) {
            logger.accept("DELETED donor " + id);
        }

        return result;
    }
}