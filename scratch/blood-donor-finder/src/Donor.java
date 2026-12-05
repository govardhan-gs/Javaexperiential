/**
 * Represents a Blood Donor.
 * Demonstrates:
 * - Inheritance (extends Person)
 * - Encapsulation (private availability status & lastDonatedDate)
 * - Polymorphism / Method Overriding (overrides getRole() and displayDetails())
 */
public class Donor extends Person {
    private AvailabilityStatus status;
    private String lastDonatedDate;

    public Donor(String id, String name, int age, String phone, String city, String bloodGroup,
                 AvailabilityStatus status, String lastDonatedDate) {
        super(id, name, age, phone, city, bloodGroup);
        if (age < 18 || age > 65) {
            throw new IllegalArgumentException("Donor age must be between 18 and 65 years.");
        }
        this.status = status;
        this.lastDonatedDate = lastDonatedDate;
    }

    public AvailabilityStatus getStatus() {
        return status;
    }

    public void setStatus(AvailabilityStatus status) {
        this.status = status;
    }

    public String getLastDonatedDate() {
        return lastDonatedDate;
    }

    public void setLastDonatedDate(String lastDonatedDate) {
        this.lastDonatedDate = lastDonatedDate;
    }

    @Override
    public String getRole() {
        return "Blood Donor";
    }

    @Override
    public void displayDetails() {
        System.out.printf("| %-6s | %-18s | %-3d | %-4s | %-12s | %-12s | %-16s |%n",
                getId(), getName(), getAge(), getBloodGroup(), getCity(), getPhone(), status.getLabel());
    }
}
