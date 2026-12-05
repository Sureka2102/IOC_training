import java.math.BigDecimal;

public enum SeatType {
    STANDARD(new BigDecimal("1.00")),
    PREMIUM(new BigDecimal("1.50"));

    private final BigDecimal priceMultiplier;

    SeatType(BigDecimal priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public BigDecimal getPriceMultiplier() {
        return priceMultiplier;
    }
}
