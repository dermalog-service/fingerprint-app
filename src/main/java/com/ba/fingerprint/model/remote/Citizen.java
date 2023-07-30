package com.ba.fingerprint.model.remote;

import com.google.gson.annotations.SerializedName;
import lombok.Data;

import java.io.Serializable;

@Data
public class Citizen implements Serializable {
    private String trackingNo;
    @SerializedName("citizen_id")
    private Integer citizenId;
    private String name;
    @SerializedName("father_name")
    private String fatherName;
    @SerializedName("identification_type")
    private String identificationType;
    @SerializedName("identity_number")
    private String identityNumber;
    @SerializedName("base64_photo")
    private String base64Photo;
    @SerializedName("base64_signature")
    private String base64Signature;
    @SerializedName("attandence_base64_photo")
    private String attandenceBase64Photo;
    @SerializedName("attandence_base64_signature")
    private String attandenceBase64Signature;
}
