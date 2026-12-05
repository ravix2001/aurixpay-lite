package com.aurixpay.core.utils;

import com.aurixpay.core.dto.AuthDTO;
import com.aurixpay.core.exceptions.BadRequestException;

public class CommonValidator {

    public static void validateAuth(AuthDTO authDTO) {
        validateEmail(authDTO.getEmail());
        validatePassword(authDTO.getPassword());
    }

    public static void validatePhoneNo(String phoneNumber) {
        String strippedPhoneNumber = phoneNumber.replaceAll("[^\\d]", "");

        if (CommonMethods.isEmpty(phoneNumber) ||
                strippedPhoneNumber.length() < 8 || strippedPhoneNumber.length() > 15) {
            throw new BadRequestException(MyConstants.ERR_MSG_BAD_REQUEST + "Phone");
        }
    }

    public static void validateEmail(String email) {
        if (CommonMethods.isEmpty(email)) {
            throw new BadRequestException("Email cannot be empty");
        }
        if (!email.matches(MyConstants.RE_EMAIL)) {
            throw new BadRequestException(MyConstants.ERR_MSG_BAD_REQUEST + "Email");
        }
    }

    public static void validatePassword(String password) {
        if (CommonMethods.isEmpty(password)) {
            throw new BadRequestException("Password cannot be empty");
        }
        if (password.length() < 8) {
            throw new BadRequestException("Password must be at least 8 characters long");
        }
    }
}

