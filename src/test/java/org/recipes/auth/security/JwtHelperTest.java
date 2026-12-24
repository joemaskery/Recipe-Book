package org.recipes.auth.security;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.Instant;
import java.util.Date;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtHelperTest {

    private static final String TEST_SECRET = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=";
    private static final String OTHER_SECRET = "YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODk=";
    private static final String USER_EMAIL = "user@example.com";

    private final JwtHelper jwtHelper = new JwtHelper(TEST_SECRET);

    @Test
    void token_is_valid_with_another_helper_using_the_same_secret() {
        // given
        final String token = jwtHelper.generateToken(USER_EMAIL);
        final JwtHelper secondHelper = new JwtHelper(TEST_SECRET);

        final UserDetails build = User.withUsername(USER_EMAIL)
                .password("unused")
                .authorities("USER")
                .build();

        // when, then
        assertThat(secondHelper.isValidForUser(secondHelper.parseToken(token), build)).isTrue();
    }

    @Test
    void token_signed_with_a_different_secret_is_rejected() {
        // given
        final String token = new JwtHelper(OTHER_SECRET).generateToken(USER_EMAIL);
        // when, then
        assertThatThrownBy(() -> jwtHelper.parseToken(token))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void malformed_token_is_rejected() {
        assertThatThrownBy(() -> jwtHelper.parseToken("not-a-jwt"))
                .isInstanceOf(JwtException.class);
    }

    @Test
    void expired_token_is_rejected() {
        // given
        final Instant now = Instant.now();
        final String expiredToken = Jwts.builder()
                .subject(USER_EMAIL)
                .issuedAt(Date.from(now.minusSeconds(120)))
                .expiration(Date.from(now.minusSeconds(60)))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(TEST_SECRET)))
                .compact();

        // when, then
        assertThatThrownBy(() -> jwtHelper.parseToken(expiredToken))
                .isInstanceOf(ExpiredJwtException.class);
    }
}
