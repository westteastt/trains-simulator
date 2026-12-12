package trainsim.trains;

import java.util.List;

/**
 * A route that loops: a track joins its last station back to its first, so
 * the train always travels in the same direction.
 */
public class CyclicalRoute extends Route {
    /**
     * @param legs as for Route, with the track from the last station back to
     *             the first as the final leg
     */
    public CyclicalRoute(List<Station> stations, List<Track> legs, Station startStation) {
        super(stations, legs, startStation);
    }

    private CyclicalRoute(CyclicalRoute other) {
        super(other);
    }

    @Override
    protected Route copy() {
        return new CyclicalRoute(this);
    }

    @Override
    public boolean isCyclical() {
        return true;
    }

    @Override
    protected int nextIndex() {
        return getCurrentIndex() == getLastIndex() ? 0 : getCurrentIndex() + 1;
    }

    @Override
    protected int nextLegIndex() {
        return getCurrentIndex();
    }
}
