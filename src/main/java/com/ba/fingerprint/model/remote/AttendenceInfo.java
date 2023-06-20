package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class AttendenceInfo implements Serializable {
    @SerializedName("tracking_no")
    private String trackingNo;
    @SerializedName("citizenData")
    private List<Citizen> citizenList;
}
