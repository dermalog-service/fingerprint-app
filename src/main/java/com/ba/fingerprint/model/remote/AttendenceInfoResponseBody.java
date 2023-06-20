package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

@Data
public class AttendenceInfoResponseBody implements Serializable {
    private String msg;
    @SerializedName("data")
    private AttendenceInfo attendenceInfo;
}
