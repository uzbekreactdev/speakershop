import java.util.List;

/** Home speaker with a voice assistant and wireless features. */
public class SmartSpeaker extends Speaker {
    private final boolean hasAIAssistant;
    private final boolean hasBluetooth;

    public SmartSpeaker(int id, String name, double price, String model, int stockQuantity, boolean hasAISupport, boolean hasBluetoothSupport) {
        super(id, name, price, model, stockQuantity);
        this.hasAIAssistant = hasAISupport;
        this.hasBluetooth = hasBluetoothSupport;
    }

    @Override
    public String getDetails() {
        return getBaseDetails("Smart Speaker")
                + " | AI assistant: " + (hasAIAssistant ? "yes" : "no")
                + " | Bluetooth: " + (hasBluetooth ? "yes" : "no");
    }

    @Override
    public List<CustomPreference> getAvailablePreferences() {
        return DummyData.getSmartSpeakerPreferences();
    }

    @Override
    public SpeakerDecorator createDecorator(ICustomOrderPreferences current) {
        return new SmartSpeakerDecorator(current);
    }
}
