package com.aurixpay.core.utils;

import java.util.List;
import java.util.UUID;

public class CommonMethods {

    public static boolean isEmpty(UUID value) {
        return value == null;
    }

    public static boolean isEmpty(String value) {
        return value == null || value.isBlank();
    }

    public static boolean isEmpty(Double d) {
        boolean isEmpty = false;
        if (d == null || d <= 0) {
            isEmpty = true;
        }
        return isEmpty;
    }

    public static boolean isEmpty(Long l) {
        boolean isEmpty = false;
        if (l == null || l <= 0) {
            isEmpty = true;
        }
        return isEmpty;
    }

    public static boolean isEmpty(List<?> list) {
        boolean isEmpty = false;
        if (list == null || list.isEmpty()) {
            isEmpty = true;
        }
        return isEmpty;
    }
}
