/**
 * Abstract base class representing a Person in the Blood Donor Finder system.
 * Demonstrates:
 * - Abstraction (abstract class & abstract methods)
 * - Encapsulation (private fields with public getters/setters)
 */
public abstract class Person {
    private final String id;
    private String name;
    private int age;
    private String phone;
    private String city;
    private String bloodGroup;

    public Person(String id, String name, int age, String phone, String city, String bloodGroup) {
        this.id = id;
        this.name = name;
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }
        this.age = age;
        if (phone == null || phone.trim().length() < 10) {
            throw new IllegalArgumentException("Phone number must be at least 10 digits.");
        }
        this.phone = phone.trim();
        this.city = city;
        if (!BloodCompatibilityChecker.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);
        }
        this.bloodGroup = bloodGroup.toUpperCase().trim();
    }

    // Abstract methods to be overridden by subclasses (Polymorphism)
    public abstract String getRole();
    public abstract void displayDetails();

    // Encapsulated Getters and Setters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        if (age < 1 || age > 120) {
            throw new IllegalArgumentException("Age must be between 1 and 120.");
        }
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        if (phone == null || phone.trim().length() < 10) {
            throw new IllegalArgumentException("Phone number must be at least 10 digits.");
        }
        this.phone = phone.trim();
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(String bloodGroup) {
        if (!BloodCompatibilityChecker.isValidBloodGroup(bloodGroup)) {
            throw new IllegalArgumentException("Invalid blood group: " + bloodGroup);
        }
        this.bloodGroup = bloodGroup.toUpperCase().trim();
    }
}
