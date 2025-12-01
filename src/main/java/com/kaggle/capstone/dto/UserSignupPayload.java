package com.kaggle.capstone.dto;

import lombok.Data;

@Data
public class UserSignupPayload {
    private String email;
    private String password;
    private String fullName;
}
