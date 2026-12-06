/**
 * Common contract for anything that can be ordered: a plain speaker
 * or a speaker wrapped with custom preferences (Decorator pattern).
 */
public interface ICustomOrderPreferences {
    double getCost();
    String getDescription();
}
