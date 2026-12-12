package trainsim.trains;

import trainsim.utils.Position;

public class SupplyStation extends Station {
    public static final String TYPE = "SupplyStation";
    private static final int MAX_TRAINS = 6;

    public SupplyStation(String stationId, Position position) {
        super(stationId, position, MAX_TRAINS);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
