package trainsim.trains;

import trainsim.utils.Position;

public class CentralStation extends Station {
    public static final String TYPE = "CentralStation";
    private static final int MAX_TRAINS = 8;

    public CentralStation(String stationId, Position position) {
        super(stationId, position, MAX_TRAINS);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
