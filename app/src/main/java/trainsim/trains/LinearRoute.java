package trainsim.trains;

import java.util.List;

/**
 * A route with two ends. No track joins its first and last stations, so the
 * train turns around when it reaches either end.
 */
public class LinearRoute extends Route {
    private boolean travellingForwards = true;

    public LinearRoute(List<Station> stations, List<Track> legs, Station startStation) {
        super(stations, legs, startStation);
    }

    private LinearRoute(LinearRoute other) {
        super(other);
        this.travellingForwards = other.travellingForwards;
    }

    @Override
    protected Route copy() {
        return new LinearRoute(this);
    }

    @Override
    public boolean isCyclical() {
        return false;
    }

    @Override
    public void advance() {
        travellingForwards = isHeadingForwards();
        super.advance();
    }

    @Override
    protected int nextIndex() {
        return isHeadingForwards() ? getCurrentIndex() + 1 : getCurrentIndex() - 1;
    }

    @Override
    protected int nextLegIndex() {
        return Math.min(getCurrentIndex(), nextIndex());
    }

    private boolean isHeadingForwards() {
        if (getCurrentIndex() == 0) {
            return true;
        }
        if (getCurrentIndex() == getLastIndex()) {
            return false;
        }
        return travellingForwards;
    }
}
