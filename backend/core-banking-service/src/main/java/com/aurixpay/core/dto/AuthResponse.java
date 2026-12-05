package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.UUID;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthResponse {

    private String accessToken;

//    private String tokenType;
//
//    private long expiresIn;

    private UUID userId;

    private String fullName;

    private String email;

    private String role;
}