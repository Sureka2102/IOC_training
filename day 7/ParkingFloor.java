import java.util.ArrayList;

public class ParkingFloor {
    private final int floorNumber;
    private final ArrayList<ParkingSpot> parkingSpots = new ArrayList<>();

    public ParkingFloor(int floorNumber) {
        this.floorNumber = floorNumber;
    }

    public void addParkingSpot(ParkingSpot parkingSpot) {
        parkingSpots.add(parkingSpot);
    }

    public ParkingSpot parkVehicle(Vehicle vehicle) {
        for (ParkingSpot spot : parkingSpots) {
            if (spot.park(vehicle)) {
                return spot;
            }
        }
        return null;
    }

    public int getAvailableSpotCount() {
        int count = 0;
        for (ParkingSpot spot : parkingSpots) {
            if (spot.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public void displaySlots() {
        System.out.println("Floor " + floorNumber + ":");
        for (ParkingSpot spot : parkingSpots) {
            System.out.println("  " + spot.getStatus());
        }
    }
}
