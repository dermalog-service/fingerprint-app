package com.ba.fingerprint.model;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@Builder
@Data
public class ConfigBean implements Serializable {
    private String baseUrl;
    private String baseUrlForImageMatch;
    private Boolean enableImageMatch;
    private Boolean enableSignatureMatch;
}
