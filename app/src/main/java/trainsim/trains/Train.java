package trainsim.trains;

import trainsim.exceptions.InvalidRouteException;
import trainsim.response.models.TrainInfoResponse;
import trainsim.utils.Position;

/**
 * A train running a fixed route. Subclasses differ in speed, capacity and
 * which route shapes they accept. Everything else is shared here.
 *
 * @invariant the train's route is a shape that its type supports
 * @invariant while docked, the train is at its route's current station
 * @invariant the total weight of the loads on board never exceeds getMaxLoadKg()
 */
public abstract class Train {
    // Each kg that slows a train takes 0.01% off its base speed.
    private static final double SLOWDOWN_PER_KG = 0.0001;

    private final String trainId;
    private final Route route;
    private Position position;
    private boolean docked = true;
    private final LoadCollection loads = new LoadCollection();

    /**
     * @throws InvalidRouteException if this train type cannot run the route's shape
     */
    protected Train(String trainId, Route route) throws InvalidRouteException {
        if (route.isCyclical() && !runsCyclicalRoutes()) {
            throw new InvalidRouteException(getType() + " cannot run a cyclical route");
        }
        this.trainId = trainId;
        this.route = route;
        this.position = route.getCurrentStation().getPosition();
    }

    /**
     * Creates the train subtype named by type and docks it at the route's
     * current station.
     *
     * @precondition type is one of the train type names, and the
     *               route's current station is not full
     * @postcondition the returned train is docked at the route's current station
     * @throws InvalidRouteException if that train type cannot run the route's shape
     */
    public static Train create(String type, String trainId, Route route) throws InvalidRouteException {
        Train train = switch (type) {
        case CommuterTrain.TYPE -> new CommuterTrain(trainId, route);
        case FreightTrain.TYPE -> new FreightTrain(trainId, route);
        case MaglevTrain.TYPE -> new MaglevTrain(trainId, route);
        case RepairTrain.REPAIR_TYPE -> new RepairTrain(trainId, route);
        default -> throw new IllegalStateException("Unknown train type: " + type);
        };
        route.getCurrentStation().dock(train);
        return train;
    }

    /**
     * Moves the train for one tick towards the next station on its route. A
     * docked train first takes on loads from its station. The train stops
     * exactly on the next station if it is within reach this tick, and
     * unloads there.
     *
     * A train that cannot cross its next track, or that would reach a full
     * station this tick, does nothing: it stays where it is and takes on no
     * loads.
     */
    public void move() {
        Station destination = route.getNextStation();
        Track track = route.getNextTrack();
        if (!canCross(track) || isBlockedBy(destination)) {
            return;
        }
        if (docked) {
            depart();
        }
        track.repair(getRepairPointsPerTick());
        double speed = getCurrentSpeed();
        if (position.isInBound(destination.getPosition(), speed)) {
            arriveAt(destination);
        } else {
            position = position.calculateNewPosition(destination.getPosition(), speed);
        }
    }

    /**
     * @return whether the station is within reach this tick but has no room
     *         for another train.
     */
    private boolean isBlockedBy(Station destination) {
        return destination.isFull() && position.isInBound(destination.getPosition(), getCurrentSpeed());
    }

    private boolean canCross(Track track) {
        return !track.isBroken() || crossesBrokenTracks();
    }

    /**
     * @return whether this train can travel along a broken track. Most trains cannot.
     */
    protected boolean crossesBrokenTracks() {
        return false;
    }

    /**
     * @return whether this train wears the track it crosses. Most trains do.
     */
    protected boolean wearsTracks() {
        return true;
    }

    /**
     * @return how much this train repairs a broken track on each tick it
     *         moves along it. Most trains repair nothing.
     */
    protected int getRepairPointsPerTick() {
        return 0;
    }

    /**
     * @return the repair points offered by the loads on board.
     */
    protected int getRepairPointsOnBoard() {
        return loads.getRepairPoints();
    }

    private void depart() {
        Station station = route.getCurrentStation();
        station.boardLoadsOnto(this);
        station.undock(this);
        docked = false;
    }

    private void arriveAt(Station destination) {
        if (wearsTracks()) {
            route.getNextTrack().wear(loads.getWeightKg());
        }
        position = destination.getPosition();
        route.advance();
        destination.dock(this);
        docked = true;
        loads.unloadAt(destination);
    }

    /**
     * Takes the load on board if this train can carry it.
     *
     * @return whether the load is now on board
     */
    public boolean embark(Load load) {
        if (!canEmbark(load)) {
            return false;
        }
        loads.add(load);
        return true;
    }

    /**
     * @return whether this train carries this kind of load, will take it to
     *         its destination before it spoils, and has room for it.
     */
    private boolean canEmbark(Load load) {
        return load.isAcceptedBy(this) && load.isReachableOn(route)
                && loads.getWeightKg() + load.getWeightKg() <= getMaxLoadKg() && load.survivesTripOn(this);
    }

    /**
     * @return the whole minutes this train would take to reach the station at
     *         its current speed, stopping at each station on the way and
     *         assuming nothing delays it.
     * @precondition the station is on the route and is not where the train is docked
     */
    public int minutesToReach(Station destination) {
        double speed = getCurrentSpeed();
        Position from = position;
        int minutes = 0;
        for (Station stop : route.stationsUntil(destination)) {
            minutes += (int) Math.ceil(from.distance(stop.getPosition()) / speed);
            from = stop.getPosition();
        }
        return minutes;
    }

    /**
     * Ages every load on board by one minute and removes any that spoil.
     */
    public void deteriorateLoads() {
        loads.deteriorate();
    }

    /**
     * @return the base speed reduced by the loads on board, in km per minute.
     */
    private double getCurrentSpeed() {
        return getBaseSpeed() * (1 - SLOWDOWN_PER_KG * loads.getSlowingWeightKg());
    }

    public abstract boolean carriesPassengers();

    public abstract boolean carriesFreight();

    /**
     * @return the type name used in InfoResponses, e.g. "CommuterTrain".
     */
    public abstract String getType();

    /**
     * @return the speed of this train type with nothing slowing it, in km per minute.
     */
    public abstract double getBaseSpeed();

    public abstract int getMaxLoadKg();

    /**
     * Called from the constructor, so implementations must not read any fields.
     *
     * @return whether this train type is allowed to run a cyclical route.
     *         Every train type can run a linear route.
     */
    protected abstract boolean runsCyclicalRoutes();

    /**
     * Builds a fresh snapshot of this train. Never store the result.
     */
    public TrainInfoResponse getInfo() {
        return new TrainInfoResponse(trainId, getLocationId(), getType(), position, loads.getInfo());
    }

    /**
     * @return the ID of the station the train is docked at, or of the track
     *         it is travelling on.
     */
    private String getLocationId() {
        if (docked) {
            return route.getCurrentStation().getStationId();
        }
        return route.getNextTrack().getTrackId();
    }
}
