import java.util.List;
import java.util.Scanner;

/**
 * Menu-driven console interface for the Emergency Blood Donor Finder and Management System.
 * Run with: java Main
 */
public class Main {
    private static final BloodBank bloodBank = new BloodBank();
    private static Scanner scanner;

    public static void main(String[] args) {
        System.out.println("==================================================================");
        System.out.println("     EMERGENCY BLOOD DONOR FINDER AND MANAGEMENT SYSTEM (JAVA)    ");
        System.out.println("==================================================================");

        try (Scanner inputScanner = new Scanner(System.in)) {
            scanner = inputScanner;
            boolean running = true;
            while (running) {
                printMenu();
                System.out.print("Enter your choice (1-7): ");
                String input = scanner.nextLine().trim();

                switch (input) {
                    case "1" -> registerDonor();
                    case "2" -> searchDonorsMenu();
                    case "3" -> updateDonorStatusMenu();
                    case "4" -> viewAllDonors();
                    case "5" -> registerRecipientAndMatch();
                    case "6" -> demonstratePolymorphism();
                    case "7" -> {
                        running = false;
                        System.out.println("\nThank you for using Emergency Blood Donor Finder. Stay safe!");
                    }
                    default -> System.out.println("\n[!] Invalid choice. Please enter a number from 1 to 7.");
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n------------------------- MAIN MENU -------------------------");
        System.out.println("1. Register New Blood Donor");
        System.out.println("2. Search Compatible Blood Donors");
        System.out.println("3. Update Donor Availability Status");
        System.out.println("4. View All Registered Donors");
        System.out.println("5. Register Recipient Emergency Request & Auto-Match");
        System.out.println("6. OOP Demo: Person -> Donor & Recipient Polymorphism");
        System.out.println("7. Exit");
        System.out.println("-------------------------------------------------------------");
    }

    private static void registerDonor() {
        System.out.println("\n--- Register New Blood Donor ---");
        try {
            System.out.print("Full Name: ");
            String name = scanner.nextLine().trim();

            System.out.print("Age (18-65): ");
            int age = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Phone Number (10 digits): ");
            String phone = scanner.nextLine().trim();

            System.out.print("City: ");
            String city = scanner.nextLine().trim();

            System.out.print("Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
            String bloodGroup = scanner.nextLine().trim().toUpperCase();

            System.out.print("Last Donated Date (e.g., 2026-08-10 or None): ");
            String lastDonated = scanner.nextLine().trim();

            Donor donor = bloodBank.addDonor(
                    name, age, phone, city, bloodGroup, AvailabilityStatus.AVAILABLE, lastDonated
            );
            System.out.println("\n[SUCCESS] Donor registered! Assigned ID: " + donor.getId());
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] Registration failed: " + e.getMessage());
        }
    }

    private static void searchDonorsMenu() {
        System.out.println("\n--- Search Blood Donors ---");
        System.out.print("Required Blood Group (A+, A-, B+, B-, AB+, AB-, O+, O-): ");
        String bloodGroup = scanner.nextLine().trim().toUpperCase();

        if (!BloodCompatibilityChecker.isValidBloodGroup(bloodGroup)) {
            System.out.println("[ERROR] Invalid blood group entered.");
            return;
        }

        System.out.println("Select Search Strategy (Polymorphism):");
        System.out.println("  1. Compatible Priority Search (Exact match first, then O- / compatible)");
        System.out.println("  2. Exact Blood Group Match Only");
        System.out.print("Choice (1 or 2): ");
        String strategyChoice = scanner.nextLine().trim();

        SearchStrategy strategy = strategyChoice.equals("2")
                ? new ExactMatchSearch()
                : new CompatiblePrioritySearch();

        System.out.print("Filter by City? (Press Enter to search all cities, or type city name): ");
        String city = scanner.nextLine().trim();

        List<Donor> results = city.isEmpty()
                ? bloodBank.searchDonors(bloodGroup, strategy)
                : bloodBank.searchDonors(bloodGroup, city, strategy);

        System.out.println("\nStrategy Used: " + strategy.getStrategyName());
        if (results.isEmpty()) {
            System.out.println("[!] No available matching donors found.");
        } else {
            printDonorTableHeader();
            for (Donor d : results) {
                d.displayDetails();
            }
            printDonorTableFooter();
        }
    }

    private static void updateDonorStatusMenu() {
        System.out.println("\n--- Update Donor Availability Status ---");
        System.out.print("Enter Donor ID (e.g., D101): ");
        String id = scanner.nextLine().trim();

        Donor donor = bloodBank.findDonorById(id);
        if (donor == null) {
            System.out.println("[ERROR] Donor with ID '" + id + "' not found.");
            return;
        }

        System.out.println("Current Status for " + donor.getName() + ": " + donor.getStatus().getLabel());
        System.out.println("Select New Status:");
        System.out.println("  1. Available");
        System.out.println("  2. Recently Donated");
        System.out.println("  3. Unavailable");
        System.out.print("Choice (1-3): ");
        String choice = scanner.nextLine().trim();

        AvailabilityStatus newStatus;
        switch (choice) {
            case "1" -> newStatus = AvailabilityStatus.AVAILABLE;
            case "2" -> newStatus = AvailabilityStatus.RECENTLY_DONATED;
            case "3" -> newStatus = AvailabilityStatus.UNAVAILABLE;
            default -> {
                System.out.println("[ERROR] Invalid status choice.");
                return;
            }
        }

        bloodBank.updateDonorStatus(id, newStatus);
        System.out.println("[SUCCESS] Updated status for " + donor.getName() + " to: " + newStatus.getLabel());
    }

    private static void viewAllDonors() {
        System.out.println("\n--- All Registered Donors (" + bloodBank.getAllDonors().size() + ") ---");
        printDonorTableHeader();
        for (Donor d : bloodBank.getAllDonors()) {
            d.displayDetails();
        }
        printDonorTableFooter();
    }

    private static void registerRecipientAndMatch() {
        System.out.println("\n--- Emergency Recipient Request ---");
        try {
            System.out.print("Patient Name: ");
            String name = scanner.nextLine().trim();
            System.out.print("Patient Age: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Contact Phone (10 digits): ");
            String phone = scanner.nextLine().trim();
            System.out.print("City: ");
            String city = scanner.nextLine().trim();
            System.out.print("Required Blood Group: ");
            String bloodGroup = scanner.nextLine().trim().toUpperCase();
            System.out.print("Hospital Name: ");
            String hospital = scanner.nextLine().trim();
            System.out.print("Urgency Level (Critical / High / Normal): ");
            String urgency = scanner.nextLine().trim();

            Recipient recipient = bloodBank.addRecipient(name, age, phone, city, bloodGroup, hospital, urgency);
            System.out.println("\n[REGISTERED] ");
            recipient.displayDetails();

            System.out.println("\n--- Auto-Matched Compatible Donors (Sorted by Priority) ---");
            List<Donor> matches = bloodBank.searchDonors(bloodGroup, new CompatiblePrioritySearch());
            if (matches.isEmpty()) {
                System.out.println("[!] No available compatible donors found right now.");
            } else {
                printDonorTableHeader();
                for (Donor d : matches) {
                    d.displayDetails();
                }
                printDonorTableFooter();
            }
        } catch (IllegalArgumentException e) {
            System.out.println("\n[ERROR] " + e.getMessage());
        }
    }

    private static void demonstratePolymorphism() {
        System.out.println("\n--- OOP Polymorphism Demonstration ---");
        System.out.println("Holding Donor and Recipient objects in a 'Person' reference:\n");

        Person p1 = bloodBank.getAllDonors().get(0);
        Person p2 = new Recipient("R999", "Arjun Mehta", 42, "9876500001", "Bengaluru", "A+", "Manipal Hospital", "Critical");

        Person[] people = { p1, p2 };
        for (Person p : people) {
            System.out.println("Role (via Person reference): " + p.getRole());
            p.displayDetails();
            System.out.println();
        }
    }

    private static void printDonorTableHeader() {
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
        System.out.println("| ID     | Name               | Age | Grp  | City         | Phone        | Status           |");
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
    }

    private static void printDonorTableFooter() {
        System.out.println("+--------+--------------------+-----+------+--------------+--------------+------------------+");
    }
}
