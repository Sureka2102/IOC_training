import java.math.BigDecimal;

public abstract class Payment {
    private final BigDecimal amount;
    private PaymentStatus status = PaymentStatus.PENDING;

    protected Payment(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Payment amount must be positive.");
        }
        this.amount = amount;
    }

    public final synchronized boolean processPayment() {
        if (status != PaymentStatus.PENDING) {
            return false;
        }
        status = authorize() ? PaymentStatus.COMPLETED : PaymentStatus.FAILED;
        return status == PaymentStatus.COMPLETED;
    }

    public final synchronized boolean refund() {
        if (status != PaymentStatus.COMPLETED) {
            return false;
        }
        status = PaymentStatus.REFUNDED;
        return true;
    }

    protected abstract boolean authorize();

    public abstract String getMethod();

    public BigDecimal getAmount() {
        return amount;
    }

    public synchronized PaymentStatus getStatus() {
        return status;
    }
}
