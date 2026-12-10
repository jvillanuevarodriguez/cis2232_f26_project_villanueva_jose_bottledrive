package info.hccis.performance.controllers;

import info.hccis.performance.entity.BottleDonation;
import info.hccis.performance.repositories.BottleDonationRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Provides endpoints restricted to the verified, authorized Google account. */
@RestController
public class SecureProfileController {

    private final BottleDonationRepository repository;

    /**
     * Creates the protected REST controller.
     *
     * @param repository the donation repository
     */
    public SecureProfileController(BottleDonationRepository repository) {
        this.repository = repository;
    }

    @Value("${bottledrive.google.allowed-email}")
    private String allowedEmail;

    /**
     * Returns the authorized user's profile.
     *
     * @param jwt the authenticated Google token
     * @return the profile or a forbidden response
     */
    @GetMapping("/apisecure/v1/user-profile")
    public ResponseEntity<Map<String, Object>> profile(@AuthenticationPrincipal Jwt jwt) {
        String email = jwt.getClaimAsString("email");

        if (!isAllowed(jwt)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("name", jwt.getClaimAsString("name"));
        profile.put("email", email);
        return ResponseEntity.ok(profile);
    }

    /**
     * Lists donations for the authorized Google account.
     *
     * @param jwt the authenticated Google token
     * @return the donations or a forbidden response
     */
    @GetMapping("/apisecure/v1/bottle-donations")
    public ResponseEntity<List<BottleDonation>> listDonations(@AuthenticationPrincipal Jwt jwt) {
        if (!isAllowed(jwt)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(repository.findAll());
    }

    private boolean isAllowed(Jwt jwt) {
        return jwt != null && Boolean.TRUE.equals(jwt.getClaimAsBoolean("email_verified"))
                && allowedEmail.equalsIgnoreCase(jwt.getClaimAsString("email"));
    }
}
