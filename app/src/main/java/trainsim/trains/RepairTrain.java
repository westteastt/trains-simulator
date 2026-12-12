package trainsim.trains;

import trainsim.exceptions.InvalidRouteException;

/**
 * A commuter train that is sent out to repair tracks. It can travel along a
 * broken track, does not wear the tracks it crosses, and repairs a broken
 * track faster when it carries technicians.
 */
public class RepairTrain extends CommuterTrain {
    public static final String REPAIR_TYPE = "RepairTrain";

    public RepairTrain(String trainId, Route route) throws InvalidRouteException {
        super(trainId, route);
    }

    @Override
    public String getType() {
        return REPAIR_TYPE;
    }

    @Override
    protected boolean crossesBrokenTracks() {
        return true;
    }

    @Override
    protected boolean wearsTracks() {
        return false;
    }

    @Override
    protected int getRepairPointsPerTick() {
        return getRepairPointsOnBoard();
    }
}
