public class SmartSpeaker extends Speaker implements ICustomOrderPreferences {
    private boolean hasAIAssistant;
    private boolean hasBluetooth;

    public SmartSpeaker(int id, String name, double price, String model, int stockQuantity, boolean hasAISupport, boolean hasBluetoothSupport) {
        super(id, name, price, model, stockQuantity);
        this.hasAIAssistant = hasAISupport;
        this.hasBluetooth = hasBluetoothSupport;
    }

    @Override
    public String getDescription() {
        return "ID: " + id + ": Smart Speaker | " + name
                + " | price: " + price
                + " | model: " + model
                + " | stock available: " + stockQuantity
                + " | AI assistant: " + (hasAIAssistant ? "yes" : "no")
                + " | Bluetooth: " + (hasBluetooth ? "yes" : "no");
    }

    @Override
    public String addCustomPreference(int id) {
        return getDescription();
    }

    @Override
    public double getCost() {
        return price;
    }
}