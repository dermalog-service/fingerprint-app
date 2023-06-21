package com.ba.fingerprint.model.remote;

import lombok.Data;

import java.io.Serializable;
@Data
public class SimpleResponse implements Serializable {
    private Object status;
    private String message;
}
