package com.ba.fingerprint.model;

import lombok.Data;

import java.io.Serializable;
@Data
public class User implements Serializable {
    private Integer userId;
    private Integer id;
    private String title;
    private Boolean completed;
}
