package com.duapar.denchant.model;

import java.util.Map;

public class CustomEnchant {

    private final String id;
    private final String displayName;
    private final int maxLevel;
    private final AppliesTo appliesTo;
    private final Map<String, Double> params;

    public CustomEnchant(String id, String displayName, int maxLevel, AppliesTo appliesTo, Map<String, Double> params) {
        this.id = id;
        this.displayName = displayName;
        this.maxLevel = maxLevel;
        this.appliesTo = appliesTo;
        this.params = params;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public AppliesTo getAppliesTo() {
        return appliesTo;
    }

    public double getParam(String key, double defaultValue) {
        Double value = params.get(key);
        return value == null ? defaultValue : value;
    }
}
