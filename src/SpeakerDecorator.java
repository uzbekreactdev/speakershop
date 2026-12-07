public abstract class SpeakerDecorator implements ICustomOrderPreferences {
    protected final ICustomOrderPreferences decoratedSpeaker;

    public SpeakerDecorator(ICustomOrderPreferences decoratedSpeaker) {
        this.decoratedSpeaker = decoratedSpeaker;
    }

    @Override
    public String addCustomPreference(int id) {
        return decoratedSpeaker.addCustomPreference(id);
    }

    @Override
    public double getCost() {
        return decoratedSpeaker.getCost();
    }

    @Override
    public String getDescription() {
        return decoratedSpeaker.getDescription();
    }
}