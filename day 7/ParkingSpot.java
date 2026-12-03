public class ParkingSpot {
    private final String spotId;
    private final Vehicle.Type supportedType;
    private Vehicle parkedVehicle;

    public ParkingSpot(String spotId, Vehicle.Type supportedType) {
        this.spotId = spotId;
        this.supportedType = supportedType;
    }

    public String getSpotId() {
        return spotId;
    }

    public boolean isAvailable() {
        return parkedVehicle == null;
    }

    public boolean canFit(Vehicle vehicle) {
        return isAvailable() && supportedType == vehicle.getType();
    }

    public boolean park(Vehicle vehicle) {
        if (!canFit(vehicle)) {
            return false;
        }
        parkedVehicle = vehicle;
        return true;
    }

    public void release() {
        parkedVehicle = null;
    }

    public String getStatus() {
        if (isAvailable()) {
            return spotId + " (" + supportedType + "): Available";
        }
        return spotId + " (" + supportedType + "): Occupied by "
                + parkedVehicle.getLicensePlate();
    }
}
