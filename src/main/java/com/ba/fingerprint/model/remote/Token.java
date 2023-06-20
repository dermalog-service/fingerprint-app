package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

@Data
public class Token implements Serializable {
    private String status;
    @SerializedName("token_type")
    private String tokenType;
    private String token;
    @SerializedName("expire_on")
    private String expireOn;
    private String msg;
}
