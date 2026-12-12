package trainsim.trains;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import trainsim.exceptions.InvalidRouteException;
import trainsim.response.models.*;

/**
 * The controller for the Trains system.
 *
 * The method signatures here are provided for you. Do NOT change the method signatures.
 *
 * This class only delegates to the domain model (Station, Track, Train, ...).
 * No simulation rules, loading logic or movement maths belong here.
 */
public class TrainsController {
    // Keyed by ID. TreeMap keeps iteration in lexicographic ID order.
    private final Map<String, Station> stations = new TreeMap<>();
    private final Map<String, Track> tracks = new TreeMap<>();
    private final Map<String, Train> trains = new TreeMap<>();

    public void createStation(String stationId, String type, double x, double y) {
        stations.put(stationId, Station.create(type, stationId, x, y));
    }

    public void createTrack(String trackId, String fromStationId, String toStationId) {
        createTrack(trackId, fromStationId, toStationId, false);
    }

    public void createTrain(String trainId, String type, String stationId, List<String> route)
            throws InvalidRouteException {
        List<Station> routeStations = new ArrayList<>();
        for (String routeStationId : route) {
            routeStations.add(stations.get(routeStationId));
        }
        Route trainRoute = Route.create(routeStations, tracks.values(), stations.get(stationId));
        trains.put(trainId, Train.create(type, trainId, trainRoute));
    }

    public List<String> listStationIds() {
        return new ArrayList<>(stations.keySet());
    }

    public List<String> listTrackIds() {
        return new ArrayList<>(tracks.keySet());
    }

    public List<String> listTrainIds() {
        return new ArrayList<>(trains.keySet());
    }

    public TrainInfoResponse getTrainInfo(String trainId) {
        return trains.get(trainId).getInfo();
    }

    public StationInfoResponse getStationInfo(String stationId) {
        return stations.get(stationId).getInfo();
    }

    public TrackInfoResponse getTrackInfo(String trackId) {
        return tracks.get(trackId).getInfo();
    }

    public void simulate() {
        for (Train train : trains.values()) {
            train.move();
        }
        for (Track track : tracks.values()) {
            track.finishTick();
        }
        for (Station station : stations.values()) {
            station.deteriorateLoads();
        }
        for (Train train : trains.values()) {
            train.deteriorateLoads();
        }
    }

    /**
     * Simulate for the specified number of minutes. You should NOT modify
     * this function.
     */
    public void simulate(int numberOfMinutes) {
        for (int i = 0; i < numberOfMinutes; i++) {
            simulate();
        }
    }

    public void createPassenger(String startStationId, String destStationId, String passengerId) {
        createPassenger(startStationId, destStationId, passengerId, false);
    }

    public void createFreight(String startStationId, String destStationId, String freightId, int weight) {
        Station destination = stations.get(destStationId);
        stations.get(startStationId).addLoad(new Freight(freightId, destination, weight));
    }

    public void createRefrigeratedFreight(String startStationId, String destStationId, String freightId, int weight,
            int minsTillSpoil) {
        Station destination = stations.get(destStationId);
        stations.get(startStationId).addLoad(new RefrigeratedFreight(freightId, destination, weight, minsTillSpoil));
    }

    public void createTrack(String trackId, String fromStationId, String toStationId, boolean isBreakable) {
        Station fromStation = stations.get(fromStationId);
        Station toStation = stations.get(toStationId);
        tracks.put(trackId, Track.create(trackId, fromStation, toStation, isBreakable));
    }

    public void createPassenger(String startStationId, String destStationId, String passengerId, boolean isTechnician) {
        Station destination = stations.get(destStationId);
        stations.get(startStationId).addLoad(Passenger.create(passengerId, destination, isTechnician));
    }
}
