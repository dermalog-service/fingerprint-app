package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
@Builder
@Data
public class CitizenRB implements Serializable {
    @SerializedName("citizen_id")
    private Integer citizenId;
    @SerializedName("attandance_photo")
    private String attandancePhoto;
    @SerializedName("attandance_signature")
    private String attandanceSignature;
}
