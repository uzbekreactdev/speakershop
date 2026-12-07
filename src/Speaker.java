public abstract class Speaker {
    protected int id;
    protected String name;
    protected double price;
    protected String model;
    protected int stockQuantity;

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
        this.stockQuantity = stockQuantity;
    }

    public abstract String getDescription();
}