import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Central BloodBank class managing donors and recipients using ArrayList + File I/O persistence.
 * Demonstrates:
 * - Collections (ArrayList)
 * - File Handling (CSV persistence in data/donors.csv and data/recipients.csv)
 * - Polymorphism (accepts any SearchStrategy + Method Overloading for searchDonors)
 */
public class BloodBank {
    private static final String DATA_DIR = "data";
    private static final String DONORS_FILE = DATA_DIR + File.separator + "donors.csv";
    private static final String RECIPIENTS_FILE = DATA_DIR + File.separator + "recipients.csv";

    private final ArrayList<Donor> donors;
    private final ArrayList<Recipient> recipients;
    private int donorCounter = 100;
    private int recipientCounter = 200;

    public BloodBank() {
        this.donors = new ArrayList<>();
        this.recipients = new ArrayList<>();
        ensureDataDir();
        if (!loadDonorsFromFile()) {
            loadSampleData();
            saveDonorsToFile();
        }
        loadRecipientsFromFile();
    }

    private void ensureDataDir() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    private void loadSampleData() {
        donors.add(new Donor("D101", "Aarav Sharma", 24, "9876543210", "Bengaluru", "O-", AvailabilityStatus.AVAILABLE, "2026-06-15"));
        donors.add(new Donor("D102", "Priya Nair", 21, "9845012345", "Bengaluru", "A+", AvailabilityStatus.AVAILABLE, "2026-05-20"));
        donors.add(new Donor("D103", "Rohan Verma", 28, "9900112233", "Mysuru", "B+", AvailabilityStatus.AVAILABLE, "2026-07-01"));
        donors.add(new Donor("D104", "Sneha Reddy", 23, "9740055667", "Bengaluru", "O+", AvailabilityStatus.RECENTLY_DONATED, "2026-11-20"));
        donors.add(new Donor("D105", "Karthik Rao", 30, "9880099887", "Hubballi", "AB+", AvailabilityStatus.AVAILABLE, "2026-04-10"));
        donors.add(new Donor("D106", "Ananya Gupta", 26, "9611223344", "Bengaluru", "A-", AvailabilityStatus.AVAILABLE, "2026-03-18"));
        donors.add(new Donor("D107", "Vikram Singh", 35, "9123456789", "Mysuru", "O-", AvailabilityStatus.UNAVAILABLE, "2026-10-05"));
        donors.add(new Donor("D108", "Meera Iyer", 22, "9988776655", "Bengaluru", "B-", AvailabilityStatus.AVAILABLE, "2026-06-30"));
        donorCounter = 108;
    }

    private boolean loadDonorsFromFile() {
        File file = new File(DONORS_FILE);
        if (!file.exists()) {
            return false;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;

                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String city = parts[4].trim();
                String bloodGroup = parts[5].trim();
                AvailabilityStatus status = AvailabilityStatus.valueOf(parts[6].trim());
                String lastDonated = parts[7].trim();

                donors.add(new Donor(id, name, age, phone, city, bloodGroup, status, lastDonated));
                updateDonorCounter(id);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[WARN] Could not load donors.csv: " + e.getMessage());
            return false;
        }
    }

    private void saveDonorsToFile() {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DONORS_FILE))) {
            writer.write("id,name,age,phone,city,bloodGroup,status,lastDonatedDate");
            writer.newLine();
            for (Donor d : donors) {
                writer.write(String.join(",",
                        safeCsv(d.getId()),
                        safeCsv(d.getName()),
                        String.valueOf(d.getAge()),
                        safeCsv(d.getPhone()),
                        safeCsv(d.getCity()),
                        safeCsv(d.getBloodGroup()),
                        d.getStatus().name(),
                        safeCsv(d.getLastDonatedDate())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not save donors.csv: " + e.getMessage());
        }
    }

    private void loadRecipientsFromFile() {
        File file = new File(RECIPIENTS_FILE);
        if (!file.exists()) return;
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (isHeader) {
                    isHeader = false;
                    continue;
                }
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",", -1);
                if (parts.length < 8) continue;

                String id = parts[0].trim();
                String name = parts[1].trim();
                int age = Integer.parseInt(parts[2].trim());
                String phone = parts[3].trim();
                String city = parts[4].trim();
                String bloodGroup = parts[5].trim();
                String hospital = parts[6].trim();
                String urgency = parts[7].trim();

                recipients.add(new Recipient(id, name, age, phone, city, bloodGroup, hospital, urgency));
                updateRecipientCounter(id);
            }
        } catch (Exception e) {
            System.err.println("[WARN] Could not load recipients.csv: " + e.getMessage());
        }
    }

    private void saveRecipientsToFile() {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(RECIPIENTS_FILE))) {
            writer.write("id,name,age,phone,city,bloodGroup,hospitalName,urgencyLevel");
            writer.newLine();
            for (Recipient r : recipients) {
                writer.write(String.join(",",
                        safeCsv(r.getId()),
                        safeCsv(r.getName()),
                        String.valueOf(r.getAge()),
                        safeCsv(r.getPhone()),
                        safeCsv(r.getCity()),
                        safeCsv(r.getBloodGroup()),
                        safeCsv(r.getHospitalName()),
                        safeCsv(r.getUrgencyLevel())
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("[WARN] Could not save recipients.csv: " + e.getMessage());
        }
    }

    private void updateDonorCounter(String id) {
        if (id.startsWith("D")) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > donorCounter) donorCounter = num;
            } catch (NumberFormatException ignored) {}
        }
    }

    private void updateRecipientCounter(String id) {
        if (id.startsWith("R")) {
            try {
                int num = Integer.parseInt(id.substring(1));
                if (num > recipientCounter) recipientCounter = num;
            } catch (NumberFormatException ignored) {}
        }
    }

    private String safeCsv(String value) {
        if (value == null) return "";
        return value.replace(",", ";").trim();
    }

    public Donor addDonor(String name, int age, String phone, String city, String bloodGroup,
                          AvailabilityStatus status, String lastDonatedDate) {
        String id = "D" + (++donorCounter);
        Donor donor = new Donor(id, name, age, phone, city, bloodGroup, status, lastDonatedDate);
        donors.add(donor);
        saveDonorsToFile();
        return donor;
    }

    public Recipient addRecipient(String name, int age, String phone, String city, String bloodGroup,
                                  String hospitalName, String urgencyLevel) {
        String id = "R" + (++recipientCounter);
        Recipient recipient = new Recipient(id, name, age, phone, city, bloodGroup, hospitalName, urgencyLevel);
        recipients.add(recipient);
        saveRecipientsToFile();
        return recipient;
    }

    public ArrayList<Donor> getAllDonors() {
        return donors;
    }

    public ArrayList<Recipient> getAllRecipients() {
        return recipients;
    }

    public Donor findDonorById(String id) {
        for (Donor d : donors) {
            if (d.getId().equalsIgnoreCase(id.trim())) {
                return d;
            }
        }
        return null;
    }

    public boolean updateDonorStatus(String donorId, AvailabilityStatus newStatus) {
        Donor donor = findDonorById(donorId);
        if (donor == null) {
            return false;
        }
        donor.setStatus(newStatus);
        saveDonorsToFile();
        return true;
    }

    // Method Overloading #1: Search using a polymorphic SearchStrategy
    public List<Donor> searchDonors(String requiredBloodGroup, SearchStrategy strategy) {
        return strategy.search(donors, requiredBloodGroup);
    }

    // Method Overloading #2: Search using a SearchStrategy AND filter by city
    public List<Donor> searchDonors(String requiredBloodGroup, String city, SearchStrategy strategy) {
        List<Donor> allMatches = strategy.search(donors, requiredBloodGroup);
        List<Donor> cityMatches = new ArrayList<>();
        for (Donor d : allMatches) {
            if (d.getCity().equalsIgnoreCase(city.trim())) {
                cityMatches.add(d);
            }
        }
        return cityMatches;
    }
}
