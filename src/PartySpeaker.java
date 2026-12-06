import java.util.List;

/** Loud portable speaker for events and parties. */
public class PartySpeaker extends Speaker {
    private final boolean hasBassBoost;
    private final boolean hasKaraoke;

    public PartySpeaker(int id, String name, double price, String model, int stockQuantity, boolean hasBassBoost, boolean hasKaraoke) {
        super(id, name, price, model, stockQuantity);
        this.hasBassBoost = hasBassBoost;
        this.hasKaraoke = hasKaraoke;
    }

    @Override
    public String getDetails() {
        return getBaseDetails("Party Speaker")
                + " | bass boost: " + (hasBassBoost ? "yes" : "no")
                + " | karaoke: " + (hasKaraoke ? "yes" : "no");
    }

    @Override
    public List<CustomPreference> getAvailablePreferences() {
        return DummyData.getPartySpeakerPreferences();
    }

    @Override
    public SpeakerDecorator createDecorator(ICustomOrderPreferences current) {
        return new PartySpeakerDecorator(current);
    }
}
