public abstract class Vehicle {
    public enum Type {
        CAR,
        BIKE
    }

    private final String licensePlate;

    protected Vehicle(String licensePlate) {
        if (licensePlate == null || licensePlate.trim().isEmpty()) {
            throw new IllegalArgumentException("License plate cannot be empty.");
        }
        this.licensePlate = licensePlate;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public abstract Type getType();

    public abstract long getHourlyRate();
}
