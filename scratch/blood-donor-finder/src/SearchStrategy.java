import java.util.List;

/**
 * Strategy interface for searching blood donors.
 * Demonstrates:
 * - Abstraction & Polymorphism (different search strategies by blood group)
 */
public interface SearchStrategy {
    List<Donor> search(List<Donor> donors, String requiredBloodGroup);
    String getStrategyName();
}
