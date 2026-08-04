package com.example.lucid.progression;

public enum LucidStat {
    BLOOM("bloom"),
    HEART("heart"),
    LUNG("lung"),
    POWER("power"),
    SPEED("speed"),
    SLIP("slip"),
    MUSH("mush"),
    LEAP("leap"),
    FLUID("fluid"),
    MASS("mass"),
    SPAN("span"),
    HATE("hate"),
    FAITH("faith"),
    DRUJ("druj");

    private final String key;

    LucidStat(String key) {
        this.key = key;
    }

    public String key() {
        return this.key;
    }
}
