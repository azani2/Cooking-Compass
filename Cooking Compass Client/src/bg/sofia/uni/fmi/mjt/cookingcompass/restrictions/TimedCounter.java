package bg.sofia.uni.fmi.mjt.cookingcompass.restrictions;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedList;
import java.util.Queue;

public class TimedCounter {
    private final ChronoUnit unit;
    private final int range;
    private final int limit;
    private final Queue<LocalDateTime> usagesWithinLimit;

    public TimedCounter(ChronoUnit unit, int limit) {
        this(unit, 1, limit);
    }

    public TimedCounter(ChronoUnit unit, int range, int limit) {
        this.unit = unit;
        this.range = range;
        this.limit = limit;
        usagesWithinLimit = new LinkedList<>();
    }

    private LocalDateTime currentEarliestValid() {
        return LocalDateTime.now().minus(range, unit);
    }

    private void refresh() {
        while (!usagesWithinLimit.isEmpty() &&
                usagesWithinLimit.peek().isBefore(currentEarliestValid())) {
            usagesWithinLimit.poll();
        }
    }

    public boolean increment() {
        if (canIncrement()) {
            return usagesWithinLimit.add(LocalDateTime.now());
        }
        return false;
    }

    public boolean canIncrement() {
        refresh();
        return usagesWithinLimit.size() < limit;
    }
}
