public class PartySpeakerDecorator extends SpeakerDecorator {
    private CustomPreference currentPreference;

    public PartySpeakerDecorator(ICustomOrderPreferences decoratedSpeaker) {
        super(decoratedSpeaker);
    }

    @Override
    public String addCustomPreference(int id) {
        CustomPreference result = DummyData.getPartySpeakerPreferences().stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);

        if (result == null) {
            throw new IllegalArgumentException("Party speaker preference not found with ID: " + id);
        }

        this.currentPreference = result;
        return decoratedSpeaker.getDescription()
                + " | Preference: " + result.getTitle() + " (+$" + result.getExtraPrice() + ")";
    }

    @Override
    public double getCost() {
        double baseCost = decoratedSpeaker.getCost();
        return currentPreference != null ? baseCost + currentPreference.getExtraPrice() : baseCost;
    }

    @Override
    public String getDescription() {
        if (currentPreference != null) {
            return decoratedSpeaker.getDescription()
                    + " | Preference: " + currentPreference.getTitle() + " (+$" + currentPreference.getExtraPrice() + ")";
        }
        return decoratedSpeaker.getDescription();
    }
}