import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Booking {
    private final String id;
    private final Customer customer;
    private final Show show;
    private final List<Seat> seats;
    private final BigDecimal totalPrice;
    private final Payment payment;
    private final LocalDateTime bookedAt;
    private BookingStatus status;

    Booking(Customer customer, Show show, List<Seat> seats, BigDecimal totalPrice, Payment payment) {
        this.id = UUID.randomUUID().toString();
        this.customer = customer;
        this.show = show;
        this.seats = Collections.unmodifiableList(new ArrayList<Seat>(seats));
        this.totalPrice = totalPrice;
        this.payment = payment;
        this.bookedAt = LocalDateTime.now();
        this.status = BookingStatus.CONFIRMED;
    }

    void markCancelled() {
        if (status != BookingStatus.CONFIRMED) {
            throw new IllegalStateException("Only confirmed bookings can be cancelled.");
        }
        status = BookingStatus.CANCELLED;
    }

    public String getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Show getShow() {
        return show;
    }

    public List<Seat> getSeats() {
        return seats;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public Payment getPayment() {
        return payment;
    }

    public LocalDateTime getBookedAt() {
        return bookedAt;
    }

    public BookingStatus getStatus() {
        return status;
    }
}
