import java.util.List;

/**
 * Decorator pattern: wraps a speaker (or another decorator) and adds
 * ONE preference on top of it. Chaining decorators stacks preferences.
 */
public abstract class SpeakerDecorator implements ICustomOrderPreferences {
    private final ICustomOrderPreferences decorated;
    private CustomPreference preference;

    public SpeakerDecorator(ICustomOrderPreferences decorated) {
        this.decorated = decorated;
    }

    /** Preferences offered for the wrapped speaker type. */
    protected abstract List<CustomPreference> getCatalog();

    /** Applies a preference by ID; throws if the ID does not exist. */
    public void addCustomPreference(int id) {
        this.preference = getCatalog().stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Preference ID " + id + " does not exist."));
    }

    /** Returns the wrapped object; used to undo the last customization. */
    public ICustomOrderPreferences getDecorated() {
        return decorated;
    }

    public CustomPreference getPreference() {
        return preference;
    }

    @Override
    public double getCost() {
        double base = decorated.getCost();
        return preference != null ? base + preference.getExtraPrice() : base;
    }

    @Override
    public String getDescription() {
        if (preference == null) {
            return decorated.getDescription();
        }
        return decorated.getDescription() + " + " + preference.getTitle()
                + String.format(" (+$%.2f)", preference.getExtraPrice());
    }
}
