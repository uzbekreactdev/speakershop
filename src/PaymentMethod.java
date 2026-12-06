/** Contract for the simulated payment options. No real payment is made. */
public interface PaymentMethod {
    String getName();
    boolean pay(double amount);
}
