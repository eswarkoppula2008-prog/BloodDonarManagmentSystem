package app;

import model.*;
import service.DonorService;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {

    private static final Scanner IN =
        new Scanner(System.in);

    private static final DonorService SERVICE =
        DonorApplication.createService();

    public static void main(String[] args) {

        System.out.println(
            "\n========================================"
        );

        System.out.println(
            "   COMMUNITY BLOOD DONOR MANAGEMENT"
        );

        System.out.println(
            "========================================"
        );

        boolean running = true;

        while (running) {

            menu();

            int choice = readInt("Choose an option: ");

            try {

                switch (choice) {

                    case 1 -> register();

                    case 2 -> showAll();

                    case 3 -> searchGroup();

                    case 4 -> searchLocation();

                    case 5 -> eligible();

                    case 6 -> compatible();

                    case 7 -> availability();

                    case 8 -> donation();

                    case 9 -> updateContact();

                    case 10 -> delete();

                    case 11 -> createRequest();

                    case 12 -> showRequests();

                    case 13 -> requestStatus();

                    case 14 -> dashboard();

                    case 15 -> byId();

                    case 0 -> {
                        running = false;
                        System.out.println(
                            "Thank you for using the system."
                        );
                    }

                    default -> System.out.println(
                        "Choose an option between 0 and 15."
                    );
                }

            } catch (RuntimeException e) {

                System.out.println(
                    "\nError: " + e.getMessage()
                );
            }

            if (running) {

                System.out.println(
                    "\nPress Enter to continue..."
                );

                IN.nextLine();
            }
        }
    }

    private static void menu() {

        System.out.println("\n============== MAIN MENU ==============");

        System.out.println("1. Register Donor");
        System.out.println("2. View All Donors");
        System.out.println("3. Search By Blood Group");
        System.out.println("4. Search By Location");
        System.out.println("5. Find Eligible Donors");
        System.out.println("6. Find Compatible Donors");
        System.out.println("7. Update Availability");
        System.out.println("8. Record Donation");
        System.out.println("9. Update Contact Details");
        System.out.println("10. Delete Donor");
        System.out.println("11. Create Blood Request");
        System.out.println("12. View Blood Requests");
        System.out.println("13. Update Request Status");
        System.out.println("14. Dashboard");
        System.out.println("15. Search Donor By ID");
        System.out.println("0. Exit");

        System.out.println("=======================================");
    }

    private static void register() {

        System.out.println("\n--- DONOR REGISTRATION ---");

        String name = text("Full Name: ");

        int age = readInt("Age: ");

        BloodGroup group = bloodGroup();

        PhoneNumber phone =
            new PhoneNumber(text("Mobile Number: "));

        Location location = location();

        Donor donor = SERVICE.registerDonor(
            name,
            age,
            group,
            phone,
            location
        );

        System.out.println(
            "\nDonor successfully registered!"
        );

        System.out.println(
            "Your Donor ID: " + donor.getDonorId()
        );
    }

    private static void showAll() {

        showDonors(SERVICE.getAllDonors());
    }

    private static void searchGroup() {

        showDonors(
            SERVICE.searchByBloodGroup(bloodGroup())
        );
    }

    private static void searchLocation() {

        showDonors(
            SERVICE.searchByLocation(location())
        );
    }

    private static void eligible() {

        System.out.println(
            "Demo eligibility uses a 90-day interval."
        );

        showDonors(
            SERVICE.searchEligible(
                bloodGroup(),
                location(),
                LocalDate.now()
            )
        );
    }

    private static void compatible() {

        BloodGroup recipient = bloodGroup();

        Location location = location();

        System.out.println(
            "\nCompatible donors for " + recipient
        );

        showDonors(
            SERVICE.findCompatibleDonors(
                recipient,
                location,
                LocalDate.now()
            )
        );
    }

    private static void availability() {

        DonorId id = donorId();

        int choice = readInt(
            "1. Available\n2. Not Available\nChoose: "
        );

        if (choice != 1 && choice != 2) {
            throw new IllegalArgumentException(
                "Choose 1 or 2."
            );
        }

        SERVICE.updateAvailability(
            id,
            choice == 1
        );

        System.out.println(
            "Availability updated successfully."
        );
    }

    private static void donation() {

        DonorId id = donorId();

        LocalDate date = date(
            "Donation Date (YYYY-MM-DD): "
        );

        SERVICE.recordDonation(id, date);

        System.out.println(
            "Donation recorded successfully."
        );
    }

    private static void updateContact() {

        DonorId id = donorId();

        PhoneNumber phone =
            new PhoneNumber(text("New Mobile: "));

        Location location = location();

        SERVICE.updateContact(
            id,
            phone,
            location
        );

        System.out.println(
            "Contact information updated."
        );
    }

    private static void delete() {

        DonorId id = donorId();

        String confirmation = text(
            "Type DELETE to confirm: "
        );

        if (confirmation.equals("DELETE")) {

            SERVICE.deleteDonor(id);

            System.out.println(
                "Donor deleted successfully."
            );

        } else {

            System.out.println(
                "Deletion cancelled."
            );
        }
    }

    private static void createRequest() {

        System.out.println(
            "\n--- CREATE BLOOD REQUEST ---"
        );

        String patient = text(
            "Patient Name/Reference: "
        );

        BloodGroup group = bloodGroup();

        int units = readInt(
            "Units Required: "
        );

        Location location = location();

        String hospital = text(
            "Hospital Name: "
        );

        String phone = text(
            "Contact Number: "
        );

        LocalDate date = date(
            "Required Date (YYYY-MM-DD): "
        );

        BloodRequest request =
            SERVICE.createRequest(
                patient,
                group,
                units,
                location,
                hospital,
                phone,
                date
            );

        System.out.println(
            "\nBlood request created successfully!"
        );

        System.out.println(
            "Request ID: " + request.requestId()
        );

        System.out.println(
            "\nPotential matching donors:"
        );

        showDonors(
            SERVICE.findCompatibleDonors(
                group,
                location,
                LocalDate.now()
            )
        );

        System.out.println(
            "Hospital verification and cross-matching are required."
        );
    }

    private static void showRequests() {

        List<BloodRequest> requests =
            SERVICE.getRequests();

        if (requests.isEmpty()) {

            System.out.println(
                "No blood requests found."
            );

            return;
        }

        for (BloodRequest r : requests) {

            System.out.println(
                "\nRequest ID: " + r.requestId()
            );

            System.out.println(
                "Patient: " + r.patientName()
            );

            System.out.println(
                "Blood Group: " + r.requiredGroup()
            );

            System.out.println(
                "Units: " + r.units()
            );

            System.out.println(
                "Hospital: " + r.hospital()
            );

            System.out.println(
                "Location: " + r.location()
            );

            System.out.println(
                "Required Date: " + r.neededBy()
            );

            System.out.println(
                "Contact: " + r.contactNumber()
            );

            System.out.println(
                "Status: " + r.status()
            );
        }
    }

    private static void requestStatus() {

        String id = text("Request ID: ");

        int choice = readInt(
            "1. Open\n2. Fulfilled\n3. Cancelled\nChoose: "
        );

        if (choice < 1 || choice > 3) {

            throw new IllegalArgumentException(
                "Choose 1, 2 or 3."
            );
        }

        SERVICE.updateRequestStatus(
            id,
            BloodRequest.Status.values()[choice - 1]
        );

        System.out.println(
            "Request status updated."
        );
    }

    private static void dashboard() {

        System.out.println(
            "\n========== DASHBOARD =========="
        );

        System.out.println(
            "Total Donors: " +
            SERVICE.getAllDonors().size()
        );

        System.out.println(
            "Available Donors: " +
            SERVICE.countAvailable()
        );

        System.out.println(
            "\nBlood Group Statistics:"
        );

        for (BloodGroup group : BloodGroup.values()) {

            System.out.println(
                group + " : " +
                SERVICE.groupSummary()
                    .getOrDefault(group, 0L)
            );
        }

        System.out.println(
            "\nTotal Blood Requests: " +
            SERVICE.getRequests().size()
        );

        System.out.println(
            "==============================="
        );
    }

    private static void byId() {

        Donor donor = SERVICE.getDonor(donorId());

        System.out.println(donor);
    }

    private static void showDonors(
            List<Donor> donors) {

        if (donors.isEmpty()) {

            System.out.println(
                "No matching donors found."
            );

            return;
        }

        for (Donor donor : donors) {

            System.out.println(
                "\n----------------------------"
            );

            System.out.println(donor);
        }

        System.out.println(
            "\nTotal Records: " + donors.size()
        );
    }

    private static BloodGroup bloodGroup() {

        BloodGroup[] groups = BloodGroup.values();

        System.out.println("\nSelect Blood Group:");

        for (int i = 0; i < groups.length; i++) {

            System.out.println(
                (i + 1) + ". " + groups[i]
            );
        }

        return BloodGroup.fromChoice(
            readInt("Choice: ")
        );
    }

    private static Location location() {

        String city = text("City: ");

        String state = text("State: ");

        return new Location(city, state);
    }

    private static DonorId donorId() {

        return DonorId.parse(
            text("Enter Donor ID: ")
        );
    }

    private static LocalDate date(String prompt) {

        try {

            return LocalDate.parse(
                text(prompt)
            );

        } catch (DateTimeParseException e) {

            throw new IllegalArgumentException(
                "Use YYYY-MM-DD format."
            );
        }
    }

    private static String text(String prompt) {

        System.out.print(prompt);

        String value = IN.nextLine().trim();

        if (value.isEmpty()) {

            throw new IllegalArgumentException(
                "Field cannot be empty."
            );
        }

        return value;
    }

    private static int readInt(String prompt) {

        System.out.print(prompt);

        try {

            return Integer.parseInt(
                IN.nextLine().trim()
            );

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                "Enter a valid number."
            );
        }
    }
}