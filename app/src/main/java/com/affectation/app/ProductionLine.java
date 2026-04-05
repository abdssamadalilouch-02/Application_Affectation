package com.affectation.app;

import java.io.Serializable;

public class ProductionLine implements Serializable {
    public static final String ID_SPECIAL = "special_cer_ind_montage";

    private String id;
    private String name;
    private int currentWorkers;
    private boolean isVisible = true;

    // Special fields for Cer_IND_Montage
    private int cerclageCount;
    private int induserCount;
    private int montageCount;

    public ProductionLine(String id, String name) {
        this.id = id;
        this.name = name;
        this.currentWorkers = 0;
    }

    public boolean isSpecial() {
        return ID_SPECIAL.equals(id);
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

    public int getCurrentWorkers() {
        return currentWorkers;
    }

    public void setCurrentWorkers(int count) {
        this.currentWorkers = count;
    }

    public boolean isVisible() {
        return isVisible;
    }

    public void setVisible(boolean visible) {
        isVisible = visible;
    }

    public int getCerclageCount() {
        return cerclageCount;
    }

    public void setCerclageCount(int count) {
        this.cerclageCount = count;
    }

    public int getInduserCount() {
        return induserCount;
    }

    public void setInduserCount(int count) {
        this.induserCount = count;
    }

    public int getMontageCount() {
        return montageCount;
    }

    public void setMontageCount(int count) {
        this.montageCount = count;
    }
}
