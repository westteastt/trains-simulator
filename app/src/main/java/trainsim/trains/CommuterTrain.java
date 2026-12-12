package trainsim.trains;

import trainsim.exceptions.InvalidRouteException;

public class CommuterTrain extends Train {
    public static final String TYPE = "CommuterTrain";
    private static final double SPEED_KM_PER_MIN = 2.0;
    private static final int MAX_LOAD_KG = 3500;

    public CommuterTrain(String trainId, Route route) throws InvalidRouteException {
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
        return true;
    }

    @Override
    public boolean carriesFreight() {
        return false;
    }
}
