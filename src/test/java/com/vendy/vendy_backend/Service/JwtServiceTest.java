package com.vendy.vendy_backend.Service;

import com.vendy.vendy_backend.config.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.WeakKeyException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String VALID_SECRET =
            "VendyBackendSuperSecretKeyForJwtSigning2026!MustBeAtLeast32Bytes";
    private static final long EXPIRATION_MS = 3_600_000L; // 1 hour

    private SecretKey expectedKey;
    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        expectedKey = Keys.hmacShaKeyFor(VALID_SECRET.getBytes(StandardCharsets.UTF_8));
        jwtService = new JwtService(VALID_SECRET, EXPIRATION_MS);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(expectedKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    @Test
    void generateToken_createsValidJwtWithSubjectAndAccountTypeClaim() {
        long beforeMs = System.currentTimeMillis();
        String token = jwtService.generateToken("user-101", "BUSINESS");
        long afterMs = System.currentTimeMillis();

        assertNotNull(token);
        assertFalse(token.isBlank());
        assertEquals(3, token.split("\\.").length);

        Claims claims = parseClaims(token);
        assertEquals("user-101", claims.getSubject());
        assertEquals("BUSINESS", claims.get("accountType", String.class));
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());

        Date issuedAt = claims.getIssuedAt();
        Date expiration = claims.getExpiration();

        assertFalse(issuedAt.getTime() < beforeMs - 1000);
        assertFalse(issuedAt.getTime() > afterMs + 1000);
        assertTrue(expiration.getTime() >= issuedAt.getTime() + EXPIRATION_MS - 1000);
        assertTrue(expiration.getTime() <= afterMs + EXPIRATION_MS + 1000);
    }

    @Test
    void generateToken_supportsDifferentSubjectsAndAccountTypes() {
        String indToken = jwtService.generateToken("user-202", "INDIVIDUAL");
        String bizToken = jwtService.generateToken("user-303", "BUSINESS");

        Claims indClaims = parseClaims(indToken);
        Claims bizClaims = parseClaims(bizToken);

        assertEquals("user-202", indClaims.getSubject());
        assertEquals("INDIVIDUAL", indClaims.get("accountType", String.class));

        assertEquals("user-303", bizClaims.getSubject());
        assertEquals("BUSINESS", bizClaims.get("accountType", String.class));

        assertNotEquals(indToken, bizToken);
    }

    @Test
    void generateToken_setsCustomExpirationDurationCorrectly() {
        long shortExpirationMs = 15_000L; // 15 seconds
        JwtService shortLivedJwtService = new JwtService(VALID_SECRET, shortExpirationMs);

        String token = shortLivedJwtService.generateToken("user-101", "BUSINESS");
        Claims claims = parseClaims(token);

        long diffMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();
        assertEquals(shortExpirationMs, diffMs);
    }

    @Test
    void constructor_throwsWeakKeyExceptionWhenSecretIsTooShort() {
        assertThrows(
                WeakKeyException.class,
                () -> new JwtService("short-secret", EXPIRATION_MS)
        );
    }

    @Test
    void generateToken_allowsNullSubjectAndOmitsSubClaim() {
        String token = jwtService.generateToken(null, "BUSINESS");

        assertNotNull(token);
        Claims claims = parseClaims(token);
        assertNull(claims.getSubject());
        assertEquals("BUSINESS", claims.get("accountType", String.class));
    }

    @Test
    void generateToken_allowsNullAccountTypeClaim() {
        String token = jwtService.generateToken("user-101", null);

        assertNotNull(token);
        Claims claims = parseClaims(token);
        assertEquals("user-101", claims.getSubject());
        assertNull(claims.get("accountType", String.class));
    }
}