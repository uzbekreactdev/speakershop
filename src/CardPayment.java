public class CardPayment {
    private String cardNumber;

    public CardPayment(String cardNumber) {
        if (cardNumber == null || cardNumber.length() != 16 || !cardNumber.matches("\\d{16}")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits.");
        }
        this.cardNumber = cardNumber;
    }

    public String getLastFourCardDigits() {
            return cardNumber.substring(12,16);
    }
}
