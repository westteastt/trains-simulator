package trainsim.trains;

import trainsim.response.models.LoadInfoResponse;

/**
 * Something a train carries from the station it was created at to its
 * destination station. Subclasses differ in what they weigh.
 */
public abstract class Load {
    private final String loadId;
    private final Station destination;

    protected Load(String loadId, Station destination) {
        this.loadId = loadId;
        this.destination = destination;
    }

    public String getLoadId() {
        return loadId;
    }

    /**
     * @return the type name used in InfoResponses, e.g. "Passenger".
     */
    public abstract String getType();

    public abstract int getWeightKg();

    /**
     * @return how much of this load's weight slows down the train carrying it.
     */
    public abstract int getSlowingWeightKg();

    /**
     * @return whether the train is a type that carries this kind of load.
     */
    public abstract boolean isAcceptedBy(Train train);

    /**
     * @return whether the route stops at this load's destination.
     */
    public boolean isReachableOn(Route route) {
        return route.visits(destination);
    }

    public boolean isBoundFor(Station station) {
        return destination.equals(station);
    }

    /**
     * @return how long the train would take to carry this load to its
     *         destination, in minutes.
     */
    protected int minutesToDestinationOn(Train train) {
        return train.minutesToReach(destination);
    }

    /**
     * @return whether this load would still be good when the train reaches
     *         its destination. Most loads never spoil.
     */
    public boolean survivesTripOn(Train train) {
        return true;
    }

    /**
     * Ages this load by one minute. Most loads are unaffected by time.
     */
    public void passMinute() {
    }

    public boolean isSpoiled() {
        return false;
    }

    /**
     * @return how much this load can add to the repair of a broken track
     *         each tick. Most loads cannot repair anything.
     */
    public int getRepairPoints() {
        return 0;
    }

    /**
     * Builds a fresh snapshot of this load. Never store the result.
     */
    public LoadInfoResponse getInfo() {
        return new LoadInfoResponse(loadId, getType());
    }
}
