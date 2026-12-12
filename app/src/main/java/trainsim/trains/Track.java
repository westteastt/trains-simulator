package trainsim.trains;

import trainsim.response.models.TrackInfoResponse;
import trainsim.utils.TrackType;

/**
 * A straight, bidirectional link between two stations. A plain track is
 * unbreakable: its durability never changes.
 */
public class Track {
    protected static final int MAX_DURABILITY = 10;

    private final String trackId;
    private final Station fromStation;
    private final Station toStation;

    public Track(String trackId, Station fromStation, Station toStation) {
        this.trackId = trackId;
        this.fromStation = fromStation;
        this.toStation = toStation;
    }

    /**
     * Creates a breakable track if isBreakable, otherwise a plain one.
     */
    public static Track create(String trackId, Station fromStation, Station toStation, boolean isBreakable) {
        if (isBreakable) {
            return new BreakableTrack(trackId, fromStation, toStation);
        }
        return new Track(trackId, fromStation, toStation);
    }

    public String getTrackId() {
        return trackId;
    }

    /**
     * @return true if this track directly joins stations a and b, in either
     *         direction (tracks are bidirectional).
     */
    public boolean connects(Station a, Station b) {
        return (fromStation.equals(a) && toStation.equals(b)) || (fromStation.equals(b) && toStation.equals(a));
    }

    /**
     * Wears the track as a train carrying the given weight finishes crossing
     * it. A plain track does not wear.
     */
    public void wear(int loadWeightKg) {
    }

    /**
     * Restores some of the track's durability. A plain track never needs repair.
     */
    public void repair(int repairPoints) {
    }

    /**
     * Settles the track's state once every train has moved this tick. A plain
     * track has nothing to settle.
     */
    public void finishTick() {
    }

    /**
     * @return whether trains are unable to use this track. A plain track
     *         never breaks.
     */
    public boolean isBroken() {
        return false;
    }

    protected TrackType getType() {
        return TrackType.NORMAL;
    }

    protected int getDurability() {
        return MAX_DURABILITY;
    }

    /**
     * Builds a fresh snapshot of this track. Never store the result.
     */
    public TrackInfoResponse getInfo() {
        return new TrackInfoResponse(trackId, fromStation.getStationId(), toStation.getStationId(), getType(),
                getDurability());
    }
}
