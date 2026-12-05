import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Search strategy that returns all AVAILABLE compatible donors,
 * sorted by compatibility priority (Exact match first, then compatible donors like O-).
 */
public class CompatiblePrioritySearch implements SearchStrategy {

    @Override
    public List<Donor> search(List<Donor> donors, String requiredBloodGroup) {
        List<Donor> matches = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getStatus() == AvailabilityStatus.AVAILABLE
                    && BloodCompatibilityChecker.isCompatible(donor.getBloodGroup(), requiredBloodGroup)) {
                matches.add(donor);
            }
        }

        // Sort by compatibility priority: 1 (Exact Match) before 2 (Compatible Match)
        matches.sort(Comparator.comparingInt(
                d -> BloodCompatibilityChecker.getCompatibilityPriority(d.getBloodGroup(), requiredBloodGroup)
        ));
        return matches;
    }

    @Override
    public String getStrategyName() {
        return "Compatible Blood Group Search (Sorted by Priority)";
    }
}
