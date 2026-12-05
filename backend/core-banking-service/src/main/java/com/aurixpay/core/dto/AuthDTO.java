package com.aurixpay.core.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthDTO {

    String fullName;

    String email;

    String phoneNumber;

    String password;
}
