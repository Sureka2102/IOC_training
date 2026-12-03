public class Main {
    public static void main(String[] args) throws InterruptedException {
        ParkingLot parkingLot = new ParkingLot("City Center");

        ParkingFloor floor = new ParkingFloor(1);
        floor.addParkingSpot(new ParkingSpot("A1", Vehicle.Type.CAR));
        floor.addParkingSpot(new ParkingSpot("A2", Vehicle.Type.CAR));
        floor.addParkingSpot(new ParkingSpot("B1", Vehicle.Type.BIKE));
        parkingLot.addFloor(floor);

        Ticket carTicket = parkingLot.parkVehicle(new Car("CAR-101"));
        parkingLot.parkVehicle(new Bike("BIKE-202"));
        parkingLot.displaySlots();

        if (carTicket != null) {
            Thread.sleep(1100);
            parkingLot.exitVehicle(carTicket.getTicketId());
        }

        parkingLot.displaySlots();
    }
}
