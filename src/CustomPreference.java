/** An optional extra for a speaker (e.g. a warranty or an accessory). */
public class CustomPreference {
    private final int id;
    private final String title;
    private final double extraPrice;

    public CustomPreference(int id, String title, double extraPrice) {
        this.id = id;
        this.title = title;
        this.extraPrice = extraPrice;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public double getExtraPrice() {
        return extraPrice;
    }
}
