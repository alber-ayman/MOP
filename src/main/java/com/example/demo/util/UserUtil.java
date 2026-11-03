package com.example.demo.util;

import jakarta.servlet.http.HttpServletRequest;
import org.json.JSONObject;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;
import java.util.Base64;

@Configuration
public class UserUtil {


    public String getUser(HttpServletRequest request) {

        String headerAuth = request.getHeader("Authorization");
        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            String jwt = headerAuth.substring(7, headerAuth.length());
            return extractUsername(jwt);
        }
        return "null";
    }

    public String extractUsername(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length < 2) {
                return "Invalid token format";
            }

            // Decode payload (2nd part)
            String payloadJson = new String(Base64.getUrlDecoder().decode(parts[1]));
            JSONObject payload = new JSONObject(payloadJson);

            String username = payload.getString("sub");
            return username;

        } catch (Exception e) {
            return "Error decoding token: " + e.getMessage();
        }
    }
}
