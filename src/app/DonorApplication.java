package app;

import repository.*;
import service.DonorService;

public final class DonorApplication {

    private DonorApplication() {
    }

    public static DonorService createService() {

        DonorRepository memory =
            new InMemoryDonorRepository();

        DonorRepository audited =
            new AuditingDonorRepository(
                memory,
                msg -> System.out.println("[AUDIT] " + msg)
            );

        return new DonorService(audited);
    }
}