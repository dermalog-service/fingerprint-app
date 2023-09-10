package com.ba.fingerprint.model.remote;

import lombok.Data;

import java.io.Serializable;

@Data
public class CompareStatus implements Serializable {
    private Boolean match;
    private String result;
}
