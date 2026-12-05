import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Screen {
    private final String id;
    private final String name;
    private final ArrayList<Seat> seats = new ArrayList<Seat>();

    public Screen(String id, String name) {
        if (id == null || id.trim().isEmpty() || name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Screen ID and name are required.");
        }
        this.id = id;
        this.name = name;
    }

    public void addSeat(Seat seat) {
        if (seat == null || getSeat(seat.getSeatNumber()) != null) {
            throw new IllegalArgumentException("Seat must be provided and have a unique number.");
        }
        seats.add(seat);
    }

    public Seat getSeat(String seatNumber) {
        for (Seat seat : seats) {
            if (seat.getSeatNumber().equals(seatNumber)) {
                return seat;
            }
        }
        return null;
    }

    public List<Seat> getSeats() {
        return Collections.unmodifiableList(seats);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
