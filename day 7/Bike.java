public class Bike extends Vehicle {
    public Bike(String licensePlate) {
        super(licensePlate);
    }

    @Override
    public Type getType() {
        return Type.BIKE;
    }

    @Override
    public long getHourlyRate() {
        return 10;
    }
}
