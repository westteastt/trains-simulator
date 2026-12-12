package trainsim.trains;

import java.util.ArrayList;
import java.util.List;

import trainsim.response.models.StationInfoResponse;
import trainsim.response.models.TrainInfoResponse;
import trainsim.utils.Position;

/**
 * A station on the rail network. Subclasses differ in how many trains they
 * can dock.
 *
 * A station is responsible for its own docked trains and the loads waiting
 * at it. It knows nothing about tracks or neighbouring stations.
 *
 * @invariant the number of docked trains never exceeds maxTrains
 */
public abstract class Station {
    private final String stationId;
    private final Position position;
    private final int maxTrains;
    private final List<Train> dockedTrains = new ArrayList<>();
    private final LoadCollection waitingLoads = new LoadCollection();

    protected Station(String stationId, Position position, int maxTrains) {
        this.stationId = stationId;
        this.position = position;
        this.maxTrains = maxTrains;
    }

    /**
     * Creates the station subtype named by type.
     *
     * @precondition type is one of the four station type names
     */
    public static Station create(String type, String stationId, double x, double y) {
        Position position = new Position(x, y);
        return switch (type) {
        case PassengerStation.TYPE -> new PassengerStation(stationId, position);
        case FreightStation.TYPE -> new FreightStation(stationId, position);
        case CentralStation.TYPE -> new CentralStation(stationId, position);
        case SupplyStation.TYPE -> new SupplyStation(stationId, position);
        default -> throw new IllegalStateException("Unknown station type: " + type);
        };
    }

    public String getStationId() {
        return stationId;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isFull() {
        return dockedTrains.size() >= maxTrains;
    }

    /**
     * @precondition !isFull()
     * @postcondition train is docked at this station
     */
    public void dock(Train train) {
        dockedTrains.add(train);
    }

    /**
     * @postcondition train is no longer docked at this station
     */
    public void undock(Train train) {
        dockedTrains.remove(train);
    }

    /**
     * @precondition this station type can store the load
     * @postcondition load is waiting at this station
     */
    public void addLoad(Load load) {
        waitingLoads.add(load);
    }

    /**
     * Offers each waiting load to the train in lexicographic ID order. A load
     * the train embarks stops waiting here.
     */
    public void boardLoadsOnto(Train train) {
        waitingLoads.offerEach(train::embark);
    }

    /**
     * Ages every waiting load by one minute and removes any that spoil.
     */
    public void deteriorateLoads() {
        waitingLoads.deteriorate();
    }

    /**
     * @return the type name used in InfoResponses, e.g. "PassengerStation".
     */
    public abstract String getType();

    /**
     * Builds a fresh snapshot of this station. Never store the result.
     */
    public StationInfoResponse getInfo() {
        List<TrainInfoResponse> trainInfos = new ArrayList<>();
        for (Train train : dockedTrains) {
            trainInfos.add(train.getInfo());
        }
        return new StationInfoResponse(stationId, getType(), position, waitingLoads.getInfo(), trainInfos);
    }
}
