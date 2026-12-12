package info.hccis.performance.controllers;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SecureProfileController {

    @Value("${bottledrive.google.allowed-email}")
    private String allowedEmail;

    @GetMapping("/apisecure/v1/user-profile")
    public ResponseEntity<Map<String, Object>> profile(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");

        if (!Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))
                || !allowedEmail.equalsIgnoreCase(email)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("name", jwt.getClaimAsString("name"));
        profile.put("email", email);
        return ResponseEntity.ok(profile);
    }
}