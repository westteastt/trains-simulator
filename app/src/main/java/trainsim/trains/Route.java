package trainsim.trains;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * The ordered stations a train travels between, the track for each leg, and
 * how far along them the train is. Subclasses differ in the shape of the
 * route: a line that is travelled back and forth, or a loop.
 */
public abstract class Route {
    private static final int MIN_CYCLICAL_STATIONS = 3;

    private final List<Station> stations;
    private final List<Track> legs;
    private int currentIndex;

    /**
     * @param legs the track joining each station to the one after it, in
     *             station order
     */
    protected Route(List<Station> stations, List<Track> legs, Station startStation) {
        this.stations = new ArrayList<>(stations);
        this.legs = new ArrayList<>(legs);
        this.currentIndex = stations.indexOf(startStation);
    }

    /**
     * Copies another route, including how far along it the train is.
     */
    protected Route(Route other) {
        this.stations = new ArrayList<>(other.stations);
        this.legs = new ArrayList<>(other.legs);
        this.currentIndex = other.currentIndex;
    }

    /**
     * Creates the route subtype that matches the layout of the tracks: a
     * cyclical route if a track joins the first and last of three or more
     * stations, otherwise a linear route.
     *
     * @precondition stations are unique, there are at least two, a track
     *               joins every consecutive pair, and startStation is one of them
     */
    public static Route create(List<Station> stations, Collection<Track> tracks, Station startStation) {
        List<Track> legs = new ArrayList<>();
        for (int i = 0; i < stations.size() - 1; i++) {
            legs.add(findTrack(stations.get(i), stations.get(i + 1), tracks).orElseThrow());
        }
        Optional<Track> closingTrack = findTrack(stations.get(stations.size() - 1), stations.get(0), tracks);
        if (stations.size() >= MIN_CYCLICAL_STATIONS && closingTrack.isPresent()) {
            legs.add(closingTrack.get());
            return new CyclicalRoute(stations, legs, startStation);
        }
        return new LinearRoute(stations, legs, startStation);
    }

    private static Optional<Track> findTrack(Station a, Station b, Collection<Track> tracks) {
        for (Track track : tracks) {
            if (track.connects(a, b)) {
                return Optional.of(track);
            }
        }
        return Optional.empty();
    }

    /**
     * @return the station the train is docked at, or the one it last left.
     */
    public Station getCurrentStation() {
        return stations.get(currentIndex);
    }

    /**
     * @return the station the train reaches next.
     */
    public Station getNextStation() {
        return stations.get(nextIndex());
    }

    /**
     * @return the track between the current station and the next station.
     */
    public Track getNextTrack() {
        return legs.get(nextLegIndex());
    }

    /**
     * @return whether the station is one of the stops on this route.
     */
    public boolean visits(Station station) {
        return stations.contains(station);
    }

    /**
     * @return the stations the train will stop at, in order, from the next
     *         station up to and including the destination.
     * @precondition visits(destination), and destination is not the current station
     */
    public List<Station> stationsUntil(Station destination) {
        Route lookahead = copy();
        List<Station> upcomingStations = new ArrayList<>();
        do {
            lookahead.advance();
            upcomingStations.add(lookahead.getCurrentStation());
        } while (!lookahead.getCurrentStation().equals(destination));
        return upcomingStations;
    }

    /**
     * @return a separate route at the same stop, so that looking ahead along
     *         it does not move this one.
     */
    protected abstract Route copy();

    /**
     * Moves the route on by one stop.
     *
     * @postcondition the current station is what the next station was
     */
    public void advance() {
        currentIndex = nextIndex();
    }

    /**
     * @return true if the route loops from its last station back to its first.
     */
    public abstract boolean isCyclical();

    /**
     * @return the index of the station the train reaches next.
     */
    protected abstract int nextIndex();

    /**
     * @return the index of the leg between the current and next stations.
     */
    protected abstract int nextLegIndex();

    protected int getCurrentIndex() {
        return currentIndex;
    }

    protected int getLastIndex() {
        return stations.size() - 1;
    }
}
