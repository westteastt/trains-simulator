package trainsim.trains;

import trainsim.utils.Position;

public class FreightStation extends Station {
    public static final String TYPE = "FreightStation";
    private static final int MAX_TRAINS = 3;

    public FreightStation(String stationId, Position position) {
        super(stationId, position, MAX_TRAINS);
    }

    @Override
    public String getType() {
        return TYPE;
    }
}
