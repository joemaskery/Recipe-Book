package org.recipes.auth.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;

@Component
public class JwtHelper {

    private static final int EXPIRATION_TIME_24_HOURS = 24;
    private static final ChronoUnit EXPIRATION_UNIT_HOURS = ChronoUnit.HOURS;

    private final SecretKey signingKey;

    public JwtHelper(@Value("${security.jwt.secret}") String secret) {
        final byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.signingKey = Keys.hmacShaKeyFor(keyBytes);
    }

    public String generateToken(final String email) {
        final Instant now = Instant.now();
        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(EXPIRATION_TIME_24_HOURS, EXPIRATION_UNIT_HOURS)))
                .signWith(signingKey)
                .compact();
    }

    public String generateTokenWithBearerPrefix(final String email) {
        return String.format("Bearer %s", generateToken(email));
    }

    public Claims parseToken(final String token) {
        return Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean isValidForUser(final Claims claims, final UserDetails userDetails) {
        return claims.getSubject() != null
                && claims.getSubject().equals(userDetails.getUsername())
                && claims.getExpiration() != null
                && claims.getExpiration().after(new Date());
    }
}
