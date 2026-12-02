package com.alpacaflow.meditrackplatform.acceptance;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Issues JWT tokens signed with the shared secret, as the IAM Service does,
 * so the scenarios can call the endpoints protected by the JWT filter.
 */
@Component
public class TestTokens {

    @Value("${authorization.jwt.secret}")
    private String secret;

    public String validToken() {
        var now = new Date();
        return Jwts.builder()
                .subject("scenario.user@meditrack.com")
                .issuedAt(now)
                .expiration(new Date(now.getTime() + 3_600_000))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)))
                .compact();
    }
}
