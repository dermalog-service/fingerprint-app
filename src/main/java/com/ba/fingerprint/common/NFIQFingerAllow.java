package com.ba.fingerprint.common;


public enum NFIQFingerAllow {
    UNKOWN(0),
    RIGHT_THUMB(40),
    RIGHT_INDEX(40),
    RIGHT_MIDDLE(40),
    RIGHT_RING(40),
    RIGHT_LITTLE(40),
    LEFT_THUMB(40),
    LEFT_INDEX(40),
    LEFT_MIDDLE(40),
    LEFT_RING(40),
    LEFT_LITTLE(40);

    private final int value;

    NFIQFingerAllow(int val) {
        this.value = val;
    }

    public int getValue() {
        return this.value;
    }

}
