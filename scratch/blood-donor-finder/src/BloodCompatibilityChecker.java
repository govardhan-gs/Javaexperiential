import java.util.Arrays;
import java.util.List;

/**
 * Encapsulates all blood group compatibility rules and priority ranking.
 * Demonstrates:
 * - Encapsulation of domain/business rules in a dedicated class
 */
public class BloodCompatibilityChecker {

    private static final List<String> VALID_GROUPS = Arrays.asList(
            "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    public static boolean isValidBloodGroup(String bloodGroup) {
        if (bloodGroup == null) return false;
        return VALID_GROUPS.contains(bloodGroup.toUpperCase().trim());
    }

    /**
     * Checks if a donor with donorGroup can donate to a recipient with recipientGroup.
     */
    public static boolean isCompatible(String donorGroup, String recipientGroup) {
        if (!isValidBloodGroup(donorGroup) || !isValidBloodGroup(recipientGroup)) {
            return false;
        }
        String d = donorGroup.toUpperCase().trim();
        String r = recipientGroup.toUpperCase().trim();

        // O- is the universal donor
        if (d.equals("O-")) return true;
        // AB+ is the universal recipient
        if (r.equals("AB+")) return true;

        return switch (r) {
            case "O+" -> d.equals("O+") || d.equals("O-");
            case "O-" -> d.equals("O-");
            case "A+" -> d.equals("A+") || d.equals("A-") || d.equals("O+") || d.equals("O-");
            case "A-" -> d.equals("A-") || d.equals("O-");
            case "B+" -> d.equals("B+") || d.equals("B-") || d.equals("O+") || d.equals("O-");
            case "B-" -> d.equals("B-") || d.equals("O-");
            case "AB-" -> d.equals("AB-") || d.equals("A-") || d.equals("B-") || d.equals("O-");
            default -> false;
        };
    }

    /**
     * Returns compatibility priority for sorting:
     * 1 = Exact match (highest priority)
     * 2 = Compatible match (e.g., O- for A+)
     * -1 = Not compatible
     */
    public static int getCompatibilityPriority(String donorGroup, String recipientGroup) {
        if (!isCompatible(donorGroup, recipientGroup)) {
            return -1;
        }
        if (donorGroup.equalsIgnoreCase(recipientGroup)) {
            return 1; // Exact match first
        }
        return 2; // Compatible match second
    }
}
