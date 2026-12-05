import java.util.ArrayList;
import java.util.List;

/**
 * Search strategy that returns only AVAILABLE donors with an EXACT blood group match.
 */
public class ExactMatchSearch implements SearchStrategy {

    @Override
    public List<Donor> search(List<Donor> donors, String requiredBloodGroup) {
        List<Donor> matches = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getStatus() == AvailabilityStatus.AVAILABLE
                    && donor.getBloodGroup().equalsIgnoreCase(requiredBloodGroup.trim())) {
                matches.add(donor);
            }
        }
        return matches;
    }

    @Override
    public String getStrategyName() {
        return "Exact Blood Group Match";
    }
}
