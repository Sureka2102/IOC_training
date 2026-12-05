public class Seat {
    private final String seatNumber;
    private final SeatType type;

    public Seat(String seatNumber, SeatType type) {
        if (seatNumber == null || seatNumber.trim().isEmpty() || type == null) {
            throw new IllegalArgumentException("Seat number and type are required.");
        }
        this.seatNumber = seatNumber;
        this.type = type;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatType getType() {
        return type;
    }

    @Override
    public String toString() {
        return seatNumber + " (" + type + ")";
    }
}
