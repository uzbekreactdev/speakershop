public class CustomPreference {
    private int id;
    private String title;
    private double extraPrice;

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