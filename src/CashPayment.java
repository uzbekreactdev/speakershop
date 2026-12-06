/** Simulated cash on delivery: the customer pays the courier. */
public class CashPayment implements PaymentMethod {
    @Override
    public String getName() {
        return "Cash on delivery";
    }

    @Override
    public boolean pay(double amount) {
        System.out.println("Please pay $" + String.format("%.2f", amount) + " in cash to the courier on delivery.");
        return true;
    }
}
