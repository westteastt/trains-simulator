package trainsim.trains;

import trainsim.exceptions.InvalidRouteException;

public class FreightTrain extends Train {
    public static final String TYPE = "FreightTrain";
    private static final double SPEED_KM_PER_MIN = 4.0;
    private static final int MAX_LOAD_KG = 7000;

    public FreightTrain(String trainId, Route route) throws InvalidRouteException {
        super(trainId, route);
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public double getBaseSpeed() {
        return SPEED_KM_PER_MIN;
    }

    @Override
    public int getMaxLoadKg() {
        return MAX_LOAD_KG;
    }

    @Override
    protected boolean runsCyclicalRoutes() {
        return false;
    }

    @Override
    public boolean carriesPassengers() {
        return false;
    }

    @Override
    public boolean carriesFreight() {
        return true;
    }
}
