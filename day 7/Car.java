public class Car extends Vehicle {
    public Car(String licensePlate) {
        super(licensePlate);
    }

    @Override
    public Type getType() {
        return Type.CAR;
    }

    @Override
    public long getHourlyRate() {
        return 20;
    }
}
