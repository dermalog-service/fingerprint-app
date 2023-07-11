package com.ba.fingerprint.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ConfigBean implements Serializable {
    private String baseUrl;
}
