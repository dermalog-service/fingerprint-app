package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

@Data
public class TrackBean implements Serializable {
    @SerializedName("tracking_no")
    private String trackingNo;
}
