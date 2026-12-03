import java.time.Duration;
import java.time.Instant;

public class Ticket {
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot parkingSpot;
    private final Instant entryTime;
    private Instant exitTime;
    private long fee;

    public Ticket(String ticketId, Vehicle vehicle, ParkingSpot parkingSpot) {
        this.ticketId = ticketId;
        this.vehicle = vehicle;
        this.parkingSpot = parkingSpot;
        this.entryTime = Instant.now();
    }

    public String getTicketId() {
        return ticketId;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public ParkingSpot getParkingSpot() {
        return parkingSpot;
    }

    public boolean isActive() {
        return exitTime == null;
    }

    public long completeExit(Instant time) {
        if (!isActive()) {
            throw new IllegalStateException("Ticket has already been used.");
        }

        exitTime = time;
        long durationMillis = Duration.between(entryTime, exitTime).toMillis();
        long millisPerHour = 60L * 60L * 1000L;
        long billableHours = Math.max(1, (durationMillis + millisPerHour - 1) / millisPerHour);
        fee = billableHours * vehicle.getHourlyRate();
        return fee;
    }

    public long getFee() {
        return fee;
    }
}
