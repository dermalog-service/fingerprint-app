package com.ba.fingerprint.base;

public enum InfoStatus {
    INFO("#00008B"),
    SUCCESS("#08f834"),
    ERROR("CD1818"),
    NONE("080202");

    private final String color;

    InfoStatus(String val) {
        this.color = val;
    }

    public String getColor() {
        return this.color;
    }
}
