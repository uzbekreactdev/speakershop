import java.util.List;

/** Decorator that offers the Party Speaker preferences. */
public class PartySpeakerDecorator extends SpeakerDecorator {

    public PartySpeakerDecorator(ICustomOrderPreferences decorated) {
        super(decorated);
    }

    @Override
    protected List<CustomPreference> getCatalog() {
        return DummyData.getPartySpeakerPreferences();
    }
}
