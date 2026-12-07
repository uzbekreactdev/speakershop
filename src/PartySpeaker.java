public class PartySpeaker extends Speaker implements ICustomOrderPreferences {
    private boolean hasBassBoost;
    private boolean hasKaraoke;

    public PartySpeaker(int id, String name, double price, String model, int stockQuantity, boolean hasBassBoost, boolean hasKaraoke) {
        super(id, name, price, model, stockQuantity);
        this.hasBassBoost = hasBassBoost;
        this.hasKaraoke = hasKaraoke;
    }

    @Override
    public String getDescription() {
        return "ID: " + id + ": Party Speaker | " + name
                + " | price: " + price
                + " | model: " + model
                + " | stock available: " + stockQuantity
                + " | bass boost: " + (hasBassBoost ? "yes" : "no")
                + " | karaoke: " + (hasKaraoke ? "yes" : "no");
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