import java.util.List;

/**
 * Abstract parent of all speakers. Holds the shared data (encapsulated)
 * and acts as the base component of the Decorator pattern.
 */
public abstract class Speaker {
    private final int id;
    private final String name;
    private final double price;
    private final String model;
    private int stockQuantity;

    public Speaker(int id, String name, double price, String model, int stockQuantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.model = model;
        this.stockQuantity = stockQuantity;
    }

    public int getId() {
        return id;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stockQuantity = stockQuantity;
    }

    // Common part of the catalogue line, reused by every child class.
    protected String getBaseDetails(String type) {
        return String.format("ID: %d | %s | %s | $%.2f | model: %s | stock: %d",
                id, type, name, price, model, stockQuantity);
    }

    /** Full catalogue line shown in the speaker list. */
    public abstract String getDetails();

}
