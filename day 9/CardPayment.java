import java.math.BigDecimal;

public class CardPayment extends Payment {
    private final String lastFourDigits;

    public CardPayment(BigDecimal amount, String lastFourDigits) {
        super(amount);
        if (lastFourDigits == null || !lastFourDigits.matches("\\d{4}")) {
            throw new IllegalArgumentException("Card payment requires the last four digits.");
        }
        this.lastFourDigits = lastFourDigits;
    }

    @Override
    protected boolean authorize() {
        return true;
    }

    @Override
    public String getMethod() {
        return "Card ending " + lastFourDigits;
    }
}
