import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class Show {
    private final String id;
    private final Movie movie;
    private final Screen screen;
    private final LocalDateTime showTime;
    private final BigDecimal ticketPrice;
    private final Set<String> bookedSeatNumbers = new HashSet<String>();

    public Show(String id, Movie movie, Screen screen, LocalDateTime showTime, BigDecimal ticketPrice) {
        if (id == null || id.trim().isEmpty() || movie == null || screen == null || showTime == null) {
            throw new IllegalArgumentException("Show ID, movie, screen and show time are required.");
        }
        if (ticketPrice == null || ticketPrice.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Ticket price must be positive.");
        }
        this.id = id;
        this.movie = movie;
        this.screen = screen;
        this.showTime = showTime;
        this.ticketPrice = ticketPrice;
    }

    public synchronized List<Seat> getAvailableSeats() {
        ArrayList<Seat> available = new ArrayList<Seat>();
        for (Seat seat : screen.getSeats()) {
            if (!bookedSeatNumbers.contains(seat.getSeatNumber())) {
                available.add(seat);
            }
        }
        return Collections.unmodifiableList(available);
    }

    public BigDecimal calculateTotalPrice(List<Seat> seats) {
        BigDecimal total = BigDecimal.ZERO;
        for (Seat seat : seats) {
            total = total.add(ticketPrice.multiply(seat.getType().getPriceMultiplier()));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    synchronized boolean reserveSeats(List<Seat> seats) {
        for (Seat seat : seats) {
            if (screen.getSeat(seat.getSeatNumber()) != seat
                    || bookedSeatNumbers.contains(seat.getSeatNumber())) {
                return false;
            }
        }
        for (Seat seat : seats) {
            bookedSeatNumbers.add(seat.getSeatNumber());
        }
        return true;
    }

    synchronized void releaseSeats(List<Seat> seats) {
        for (Seat seat : seats) {
            bookedSeatNumbers.remove(seat.getSeatNumber());
        }
    }

    public String getId() {
        return id;
    }

    public Movie getMovie() {
        return movie;
    }

    public Screen getScreen() {
        return screen;
    }

    public LocalDateTime getShowTime() {
        return showTime;
    }

    public BigDecimal getTicketPrice() {
        return ticketPrice;
    }
}
