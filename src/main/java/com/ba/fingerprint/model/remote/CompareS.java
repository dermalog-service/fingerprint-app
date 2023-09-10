package com.ba.fingerprint.model.remote;

public enum CompareS {
    SAME_SIGNATURE("same_signature"),
    DIFFERENT_SIGNATURES("different_signatures");
    private String value;
    CompareS(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
