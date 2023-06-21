package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Builder
@Data
public class AttendanceInfoRB implements Serializable {
    private Integer status = 1;
    private String message;
    @SerializedName("is_matched")
    private boolean isMatched;
    @SerializedName("tracking_no")
    private String trackingNo;
    @SerializedName("citizenData")
    private List<CitizenRB> citizenRBList;
}
