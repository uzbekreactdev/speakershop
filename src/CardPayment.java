/** Simulated card payment. Only the last four digits are kept. */
public class CardPayment implements PaymentMethod {
    private final String lastFour;

    public CardPayment(String cardNumber) {
        String digits = cardNumber.replaceAll("[\\s-]", "");
        if (!digits.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must contain exactly 16 digits.");
        }
        this.lastFour = digits.substring(12);
    }

    @Override
    public String getName() {
        return "Card (**** " + lastFour + ")";
    }

    @Override
    public boolean pay(double amount) {
        System.out.println("Processing card payment of $" + String.format("%.2f", amount) + "...");
        System.out.println("Payment approved.");
        return true;
    }
}
