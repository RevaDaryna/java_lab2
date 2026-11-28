package ua.kpi.comsys.collections;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionHistoryManagerTest {

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -100})
    void constructorRejectsNonPositiveCapacity(int capacity) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> new ActionHistoryManager(capacity));

        assertEquals("maxCapacity must be greater than 0", ex.getMessage());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void performActionRejectsNullOrBlank(String action) {
        ActionHistoryManager manager = new ActionHistoryManager(5);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> manager.performAction(action));

        assertEquals("Action cannot be null or blank", ex.getMessage());
        assertEquals(0, manager.getHistorySize());
    }

    @Test
    void historyIsOrderedFromNewestToOldest() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        manager.performAction("A");
        manager.performAction("B");
        manager.performAction("C");

        assertEquals(List.of("C", "B", "A"), manager.getHistory());
        assertEquals(3, manager.getHistorySize());
    }

    @Test
    void oldestActionIsRemovedWhenCapacityExceeded() {
        ActionHistoryManager manager = new ActionHistoryManager(3);
        manager.performAction("A");
        manager.performAction("B");
        manager.performAction("C");
        manager.performAction("D");

        assertEquals(List.of("D", "C", "B"), manager.getHistory());
        assertEquals(3, manager.getHistorySize());
    }

    @Test
    void capacityOfOneKeepsOnlyLatestAction() {
        ActionHistoryManager manager = new ActionHistoryManager(1);
        manager.performAction("A");
        manager.performAction("B");

        assertEquals(List.of("B"), manager.getHistory());
    }

    @Test
    void undoReturnsActionsInLifoOrder() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        manager.performAction("A");
        manager.performAction("B");
        manager.performAction("C");

        assertEquals("C", manager.undo());
        assertEquals("B", manager.undo());
        assertEquals("A", manager.undo());
        assertEquals(0, manager.getHistorySize());
    }

    @Test
    void undoOnEmptyHistoryReturnsNull() {
        ActionHistoryManager manager = new ActionHistoryManager(5);

        assertNull(manager.undo());
    }

    @Test
    void undoDoesNotReturnEvictedAction() {
        ActionHistoryManager manager = new ActionHistoryManager(2);
        manager.performAction("A");
        manager.performAction("B");
        manager.performAction("C");

        assertEquals("C", manager.undo());
        assertEquals("B", manager.undo());
        assertNull(manager.undo());
    }

    @Test
    void peekReturnsNewestWithoutRemoving() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        manager.performAction("A");
        manager.performAction("B");

        assertEquals("B", manager.peekRecentAction());
        assertEquals("B", manager.peekRecentAction());
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void peekOnEmptyHistoryReturnsNull() {
        ActionHistoryManager manager = new ActionHistoryManager(5);

        assertNull(manager.peekRecentAction());
    }

    @Test
    void getHistoryOnEmptyReturnsEmptyList() {
        ActionHistoryManager manager = new ActionHistoryManager(5);

        assertTrue(manager.getHistory().isEmpty());
    }

    @Test
    void modifyingReturnedHistoryDoesNotAffectManager() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        manager.performAction("A");
        manager.performAction("B");

        List<String> history = manager.getHistory();
        history.clear();
        history.add("X");

        assertEquals(List.of("B", "A"), manager.getHistory());
        assertEquals(2, manager.getHistorySize());
    }

    @Test
    void clearRemovesAllActions() {
        ActionHistoryManager manager = new ActionHistoryManager(5);
        manager.performAction("A");
        manager.performAction("B");

        manager.clear();

        assertEquals(0, manager.getHistorySize());
        assertTrue(manager.getHistory().isEmpty());
        assertNull(manager.undo());
        assertNull(manager.peekRecentAction());
    }

    @Test
    void canAddActionsAfterClear() {
        ActionHistoryManager manager = new ActionHistoryManager(2);
        manager.performAction("A");
        manager.clear();
        manager.performAction("B");

        assertEquals(List.of("B"), manager.getHistory());
    }
}
