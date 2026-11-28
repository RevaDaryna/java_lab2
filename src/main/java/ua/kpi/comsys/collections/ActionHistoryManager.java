package ua.kpi.comsys.collections;

import java.util.ArrayDeque;
import java.util.Deque;

public class ActionHistoryManager {

    private final Deque<String> history;
    private final int maxCapacity;

    public ActionHistoryManager(int maxCapacity) {
        if (maxCapacity <= 0) {
            throw new IllegalArgumentException("maxCapacity must be greater than 0");
        }
        this.maxCapacity = maxCapacity;
        this.history = new ArrayDeque<>();
    }

    public void performAction(String action) {
        if (action == null || action.isBlank()) {
            throw new IllegalArgumentException("Action cannot be null or blank");
        }
        history.addFirst(action);
        if (history.size() > maxCapacity) {
            history.removeLast();
        }
    }
}
