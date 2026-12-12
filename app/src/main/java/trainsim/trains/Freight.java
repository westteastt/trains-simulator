package trainsim.trains;

/**
 * Goods travelling to a station. Each piece of freight has its own weight.
 */
public class Freight extends Load {
    private final int weightKg;

    /**
     * @precondition weightKg > 0
     */
    public Freight(String freightId, Station destination, int weightKg) {
        super(freightId, destination);
        this.weightKg = weightKg;
    }

    @Override
    public String getType() {
        return "Freight";
    }

    @Override
    public int getWeightKg() {
        return weightKg;
    }

    @Override
    public boolean isAcceptedBy(Train train) {
        return train.carriesFreight();
    }

    @Override
    public int getSlowingWeightKg() {
        return weightKg;
    }
}
