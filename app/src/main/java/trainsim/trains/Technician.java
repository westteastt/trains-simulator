package trainsim.trains;

/**
 * A passenger who can repair tracks. A technician travels like any other
 * passenger.
 */
public class Technician extends Passenger {
    private static final int REPAIR_POINTS = 2;

    public Technician(String technicianId, Station destination) {
        super(technicianId, destination);
    }

    @Override
    public String getType() {
        return "Technician";
    }

    @Override
    public int getRepairPoints() {
        return REPAIR_POINTS;
    }
}
