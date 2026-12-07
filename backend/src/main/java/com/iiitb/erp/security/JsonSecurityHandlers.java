package com.iiitb.erp.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

/** 401 / 403 raised by the security filter chain, in the same JSON shape as ErrorResponse. */
public final class JsonSecurityHandlers {
    private JsonSecurityHandlers() {
    }

    public static AuthenticationEntryPoint unauthorized() {
        return (req, res, ex) -> write(req, res, HttpServletResponse.SC_UNAUTHORIZED,
                "Unauthorized", "Please log in");
    }

    public static AccessDeniedHandler forbidden() {
        return (req, res, ex) -> write(req, res, HttpServletResponse.SC_FORBIDDEN,
                "Forbidden", "You do not have permission to access this resource");
    }

    private static void write(HttpServletRequest req, HttpServletResponse res,
                              int status, String error, String message) throws IOException {
        res.setStatus(status);
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        res.getWriter().write("{\"status\":" + status
                + ",\"error\":\"" + error + "\""
                + ",\"message\":\"" + message + "\""
                + ",\"path\":\"" + escape(req.getRequestURI()) + "\""
                + ",\"timestamp\":\"" + Instant.now() + "\"}");
    }

    private static String escape(String s) {
        return s == null ? "" : s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
