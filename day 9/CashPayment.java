import java.math.BigDecimal;

public class CashPayment extends Payment {
    public CashPayment(BigDecimal amount) {
        super(amount);
    }

    @Override
    protected boolean authorize() {
        return true;
    }

    @Override
    public String getMethod() {
        return "Cash";
    }
}
