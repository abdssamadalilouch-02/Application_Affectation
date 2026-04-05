package com.affectation.app;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class Shift implements Serializable {
    private String id;
    private String name;
    private String startTime = "00:00";
    private String endTime = "00:00";
    // lineId -> target worker count
    private Map<String, Integer> targetWorkers;

    public Shift(String id, String name) {
        this.id = id;
        this.name = name;
        this.targetWorkers = new HashMap<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Map<String, Integer> getTargetWorkers() {
        return targetWorkers;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public int getTarget(String lineId) {
        Integer t = targetWorkers.get(lineId);
        return t != null ? t : 0;
    }

    public void setTarget(String lineId, int target) {
        targetWorkers.put(lineId, target);
    }
}
