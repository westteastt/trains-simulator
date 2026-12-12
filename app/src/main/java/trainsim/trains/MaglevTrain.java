package trainsim.trains;

import trainsim.exceptions.InvalidRouteException;

public class MaglevTrain extends Train {
    public static final String TYPE = "MaglevTrain";
    private static final double SPEED_KM_PER_MIN = 6.0;
    private static final int MAX_LOAD_KG = 6000;

    public MaglevTrain(String trainId, Route route) throws InvalidRouteException {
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
        return true;
    }

    @Override
    public boolean carriesPassengers() {
        return true;
    }

    @Override
    public boolean carriesFreight() {
        return true;
    }
}
