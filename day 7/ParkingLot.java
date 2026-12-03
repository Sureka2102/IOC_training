import java.time.Instant;
import java.util.ArrayList;

public class ParkingLot {
    private final String name;
    private final ArrayList<ParkingFloor> floors = new ArrayList<>();
    private final ArrayList<Ticket> tickets = new ArrayList<>();
    private int nextTicketNumber = 1;

    public ParkingLot(String name) {
        this.name = name;
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            ParkingSpot spot = floor.parkVehicle(vehicle);
            if (spot != null) {
                Ticket ticket = new Ticket("T" + nextTicketNumber++, vehicle, spot);
                tickets.add(ticket);
                System.out.println(vehicle.getLicensePlate() + " parked in "
                        + spot.getSpotId() + ". Ticket: " + ticket.getTicketId());
                return ticket;
            }
        }

        System.out.println("No suitable parking spot is available for "
                + vehicle.getLicensePlate() + ".");
        return null;
    }

    public long exitVehicle(String ticketId) {
        for (Ticket ticket : tickets) {
            if (ticket.getTicketId().equals(ticketId) && ticket.isActive()) {
                long fee = ticket.completeExit(Instant.now());
                ticket.getParkingSpot().release();
                System.out.println(ticket.getVehicle().getLicensePlate()
                        + " exited. Fee: $" + fee);
                return fee;
            }
        }

        throw new IllegalArgumentException("No active ticket found with ID " + ticketId + ".");
    }

    public void displaySlots() {
        System.out.println("\n" + name + " parking slots:");
        for (ParkingFloor floor : floors) {
            floor.displaySlots();
        }
    }
}
