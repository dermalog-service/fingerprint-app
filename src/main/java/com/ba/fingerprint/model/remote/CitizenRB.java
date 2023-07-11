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
    @SerializedName("is_img_matched")
    private Integer isImgMatched;
    @SerializedName("is_sign_matched")
    private Integer isSignMatched;
    @SerializedName("attandance_left_fingerprint")
    private String attandanceLeftFingerprint;
    @SerializedName("attandance_right_fingerprint")
    private String attandanceRightFingerprint;
    @SerializedName("attandance_thumb_fingerprint")
    private String attandanceThumbFingerprint;

}
