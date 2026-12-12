package trainsim.trains;

import trainsim.utils.TrackType;

/**
 * A track that wears out as trains cross it and cannot be used while broken.
 *
 * @invariant durability is between MIN_DURABILITY and MAX_DURABILITY
 */
public class BreakableTrack extends Track {
    private static final int MIN_DURABILITY = 0;
    private static final int REPAIR_PER_TICK = 1;
    private static final int BASE_WEAR = 1;
    // A train does one extra point of wear for each tonne it carries, rounded up.
    private static final double KG_PER_WEAR_POINT = 1000.0;

    private int durability = MAX_DURABILITY;
    private boolean broken = false;

    public BreakableTrack(String trackId, Station fromStation, Station toStation) {
        super(trackId, fromStation, toStation);
    }

    @Override
    public void wear(int loadWeightKg) {
        int wearPoints = BASE_WEAR + (int) Math.ceil(loadWeightKg / KG_PER_WEAR_POINT);
        durability = Math.max(MIN_DURABILITY, durability - wearPoints);
    }

    /**
     * Repairs the track if it is broken, then settles whether it is broken.
     * A track with no durability left breaks, and a broken track is usable
     * again once it is fully repaired. This happens here and not in wear, so
     * the track's state only changes after every train has moved.
     */
    @Override
    public void finishTick() {
        repair(REPAIR_PER_TICK);
        if (durability == MIN_DURABILITY) {
            broken = true;
        } else if (durability == MAX_DURABILITY) {
            broken = false;
        }
    }

    /**
     * Restores durability, but only while the track is broken.
     */
    @Override
    public void repair(int repairPoints) {
        if (broken) {
            durability = Math.min(MAX_DURABILITY, durability + repairPoints);
        }
    }

    @Override
    public boolean isBroken() {
        return broken;
    }

    @Override
    protected TrackType getType() {
        return broken ? TrackType.BROKEN : TrackType.UNBROKEN;
    }

    @Override
    protected int getDurability() {
        return durability;
    }
}
