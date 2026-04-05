package com.affectation.app;

import java.util.List;

public class HistoryEntry {
    private final String shiftName;
    private final String date;
    private final String time;
    private final List<String> lineNames;
    private final List<Integer> workers;
    private final List<Integer> lineTotals;
    private final List<Boolean> versementStatuses;
    private final List<Boolean> paletisationStatuses;
    private final String startTime;
    private final String endTime;
    private boolean expanded;
    private final List<Integer> cerclageCounts;
    private final List<Integer> induserCounts;
    private final List<Integer> montageCounts;
    private final List<Integer> cerclageTargets;
    private final List<Integer> induserTargets;
    private final List<Integer> montageTargets;

    // Persisted Summary Totals
    private final int totalHPresent;
    private final int totalHTarget;
    private final int totalWPresent;
    private final int totalWTarget;
    private final int totalCIMPresent;
    private final int totalCIMTarget;

    public HistoryEntry(String shiftName, String date, String time,
            String startTime, String endTime,
            List<String> lineNames, List<Integer> workers, List<Integer> lineTotals,
            List<Boolean> versementStatuses, List<Boolean> paletisationStatuses,
            List<Integer> cerCounts, List<Integer> indCounts, List<Integer> monCounts,
            List<Integer> cerTargs, List<Integer> indTargs, List<Integer> monTargs,
            int totalHPresent, int totalHTarget,
            int totalWPresent, int totalWTarget,
            int totalCIMPresent, int totalCIMTarget) {
        this.shiftName = shiftName;
        this.date = date;
        this.time = time;
        this.startTime = startTime;
        this.endTime = endTime;
        this.lineNames = lineNames;
        this.workers = workers;
        this.lineTotals = lineTotals;
        this.versementStatuses = versementStatuses;
        this.paletisationStatuses = paletisationStatuses;
        this.cerclageCounts = cerCounts;
        this.induserCounts = indCounts;
        this.montageCounts = monCounts;
        this.cerclageTargets = cerTargs;
        this.induserTargets = indTargs;
        this.montageTargets = monTargs;
        this.totalHPresent = totalHPresent;
        this.totalHTarget = totalHTarget;
        this.totalWPresent = totalWPresent;
        this.totalWTarget = totalWTarget;
        this.totalCIMPresent = totalCIMPresent;
        this.totalCIMTarget = totalCIMTarget;
        this.expanded = false;
    }

    public String getShiftName() {
        return shiftName;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public List<String> getLineNames() {
        return lineNames;
    }

    public List<Integer> getWorkers() {
        return workers;
    }

    public List<Integer> getLineTotals() {
        return lineTotals;
    }

    public List<Boolean> getVersementStatuses() {
        return versementStatuses;
    }

    public List<Boolean> getPaletisationStatuses() {
        return paletisationStatuses;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public boolean isExpanded() {
        return expanded;
    }

    public List<Integer> getCerclageCounts() {
        return cerclageCounts;
    }

    public List<Integer> getInduserCounts() {
        return induserCounts;
    }

    public List<Integer> getMontageCounts() {
        return montageCounts;
    }

    public List<Integer> getCerclageTargets() {
        return cerclageTargets;
    }

    public List<Integer> getInduserTargets() {
        return induserTargets;
    }

    public List<Integer> getMontageTargets() {
        return montageTargets;
    }

    public void setExpanded(boolean expanded) {
        this.expanded = expanded;
    }

    public int getTotalWorkers() {
        if (totalWPresent > 0 || totalCIMPresent > 0) {
            return totalWPresent + totalCIMPresent;
        }
        int total = 0;
        for (int w : workers)
            total += w;
        for (int w : cerclageCounts)
            total += w;
        for (int w : induserCounts)
            total += w;
        for (int w : montageCounts)
            total += w;
        return total;
    }

    public int getTotalHPresent() {
        return totalHPresent;
    }

    public int getTotalHTarget() {
        return totalHTarget;
    }

    public int getTotalWPresent() {
        return totalWPresent;
    }

    public int getTotalWTarget() {
        return totalWTarget;
    }

    public int getTotalCIMPresent() {
        return totalCIMPresent;
    }

    public int getTotalCIMTarget() {
        return totalCIMTarget;
    }
}
