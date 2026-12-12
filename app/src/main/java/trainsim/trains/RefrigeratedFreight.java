package trainsim.trains;

/**
 * Freight that spoils a set number of minutes after it is created.
 */
public class RefrigeratedFreight extends Freight {
    private int minutesTillSpoil;

    /**
     * @precondition weightKg > 0 and minutesTillSpoil > 0
     */
    public RefrigeratedFreight(String freightId, Station destination, int weightKg, int minutesTillSpoil) {
        super(freightId, destination, weightKg);
        this.minutesTillSpoil = minutesTillSpoil;
    }

    @Override
    public String getType() {
        return "RefrigeratedFreight";
    }

    @Override
    public boolean survivesTripOn(Train train) {
        return minutesToDestinationOn(train) <= minutesTillSpoil;
    }

    @Override
    public void passMinute() {
        minutesTillSpoil--;
    }

    @Override
    public boolean isSpoiled() {
        return minutesTillSpoil <= 0;
    }
}
