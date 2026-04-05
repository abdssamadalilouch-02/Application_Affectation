package com.affectation.app;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class LogicTest {

    @Test
    public void testShiftTargetLogic() {
        Shift shift = new Shift("s1", "Shift 1");
        shift.setTarget("line1", 5);
        shift.setTarget("line2", 10);

        assertEquals(5, shift.getTarget("line1"));
        assertEquals(10, shift.getTarget("line2"));
        assertEquals(0, shift.getTarget("line3")); // Default for unset
    }

    @Test
    public void testHistoryEntryTotal() {
        List<String> names = new ArrayList<>();
        names.add("L1"); names.add("L2");
        
        List<Integer> workers = new ArrayList<>();
        workers.add(3); workers.add(7);

        List<Integer> targets = new ArrayList<>();
        targets.add(5); targets.add(10);

        HistoryEntry entry = new HistoryEntry("S1", "2026-04-04", "22:00", names, workers, targets);
        
        assertEquals(10, entry.getTotalWorkers());
    }

    @Test
    public void testProductionLineCount() {
        ProductionLine line = new ProductionLine("l1", "Line 1");
        line.setCurrentWorkers(5);
        assertEquals(5, line.getCurrentWorkers());
        
        line.setCurrentWorkers(line.getCurrentWorkers() + 1);
        assertEquals(6, line.getCurrentWorkers());
    }
}
