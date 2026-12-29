package repository;

import model.*;
import java.util.*;

public interface DonorRepository {

    void add(Donor donor);

    Optional<Donor> findById(DonorId id);

    List<Donor> findAll();

    void update(Donor donor);

    boolean delete(DonorId id);
}