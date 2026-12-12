package trainsim.trains;

import trainsim.utils.Position;

public class PassengerStation extends Station {
    public static final String TYPE = "PassengerStation";
    private static final int MAX_TRAINS = 4;

    public PassengerStation(String stationId, Position position) {
        super(stationId, position, MAX_TRAINS);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
