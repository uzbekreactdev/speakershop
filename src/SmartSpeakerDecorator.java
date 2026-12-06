import java.util.List;

/** Decorator that offers the Smart Speaker preferences. */
public class SmartSpeakerDecorator extends SpeakerDecorator {

    public SmartSpeakerDecorator(ICustomOrderPreferences decorated) {
        super(decorated);
    }

    @Override
    protected List<CustomPreference> getCatalog() {
        return DummyData.getSmartSpeakerPreferences();
    }
}
