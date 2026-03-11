package com.coforge.training.microblog.util;

import jakarta.servlet.http.HttpServletRequest;

public final class RequestUser {
    private RequestUser() { }

    public static Long getUserId(HttpServletRequest request) {
        String header = request.getHeader("X-User-Id");
        if (header == null || header.isBlank()) return null;
        try {
            return Long.parseLong(header);
        } catch (NumberFormatException ex) {
            return null;
        }
    }
}