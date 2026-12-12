package trainsim.trains;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

import trainsim.response.models.LoadInfoResponse;

/**
 * The loads held in one place, such as waiting at a station or on board a
 * train, kept in lexicographic ID order.
 */
public class LoadCollection {
    // Keyed by load ID. TreeMap keeps the loads in lexicographic ID order.
    private final Map<String, Load> loads = new TreeMap<>();

    public void add(Load load) {
        loads.put(load.getLoadId(), load);
    }

    /**
     * Offers each load to the taker in lexicographic ID order. A load the
     * taker accepts leaves this collection.
     *
     * @param taker returns true if it has taken the load it was offered
     */
    public void offerEach(Predicate<Load> taker) {
        Iterator<Load> remainingLoads = loads.values().iterator();
        while (remainingLoads.hasNext()) {
            if (taker.test(remainingLoads.next())) {
                remainingLoads.remove();
            }
        }
    }

    /**
     * Removes every load whose destination is the station.
     */
    public void unloadAt(Station station) {
        loads.values().removeIf(load -> load.isBoundFor(station));
    }

    /**
     * Ages every load by one minute and removes any that spoil.
     */
    public void deteriorate() {
        loads.values().forEach(Load::passMinute);
        loads.values().removeIf(Load::isSpoiled);
    }

    public int getWeightKg() {
        return totalOf(Load::getWeightKg);
    }

    /**
     * @return how much of the loads' weight slows down a train carrying them.
     */
    public int getSlowingWeightKg() {
        return totalOf(Load::getSlowingWeightKg);
    }

    /**
     * @return how much the loads together can add to the repair of a broken
     *         track each tick.
     */
    public int getRepairPoints() {
        return totalOf(Load::getRepairPoints);
    }

    /**
     * @param amount the number to read from each load
     * @return that number added up across every load
     */
    private int totalOf(ToIntFunction<Load> amount) {
        int total = 0;
        for (Load load : loads.values()) {
            total += amount.applyAsInt(load);
        }
        return total;
    }

    /**
     * Builds a fresh snapshot of each load, in ID order. Never store the result.
     */
    public List<LoadInfoResponse> getInfo() {
        List<LoadInfoResponse> loadInfos = new ArrayList<>();
        for (Load load : loads.values()) {
            loadInfos.add(load.getInfo());
        }
        return loadInfos;
    }
}
