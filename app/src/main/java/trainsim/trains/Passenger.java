package trainsim.trains;

/**
 * A person travelling to a station. Every passenger weighs the same.
 */
public class Passenger extends Load {
    private static final int WEIGHT_KG = 70;

    public Passenger(String passengerId, Station destination) {
        super(passengerId, destination);
    }

    /**
     * Creates a technician if isTechnician, otherwise an ordinary passenger.
     */
    public static Passenger create(String passengerId, Station destination, boolean isTechnician) {
        if (isTechnician) {
            return new Technician(passengerId, destination);
        }
        return new Passenger(passengerId, destination);
    }

    @Override
    public String getType() {
        return "Passenger";
    }

    @Override
    public int getWeightKg() {
        return WEIGHT_KG;
    }

    @Override
    public boolean isAcceptedBy(Train train) {
        return train.carriesPassengers();
    }

    @Override
    public int getSlowingWeightKg() {
        return 0;
    }
}
