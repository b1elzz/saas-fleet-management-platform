package com.fleet.auth.infrastructure.adapter;

import com.fleet.auth.domain.service.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Implementation of JWT Token Provider using jjwt library.
 */
@Component
public class JwtTokenProviderImpl implements JwtTokenProvider {

    private final SecretKey secretKey;
    private final long accessTokenValidity;
    private final long refreshTokenValidity;

    public JwtTokenProviderImpl(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.expiration:86400000}") long accessTokenValidity,
            @Value("${jwt.refresh-expiration:604800000}") long refreshTokenValidity) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValidity = accessTokenValidity;
        this.refreshTokenValidity = refreshTokenValidity;
    }

    @Override
    public String generateAccessToken(UUID userId, UUID tenantId, String email, Set<String> roles) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenValidity);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("tenantId", tenantId.toString())
                .claim("email", email)
                .claim("roles", roles)
                .claim("type", "access")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    @Override
    public String generateRefreshToken(UUID userId, UUID tenantId) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + refreshTokenValidity);

        return Jwts.builder()
                .subject(userId.toString())
                .claim("tenantId", tenantId.toString())
                .claim("type", "refresh")
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(secretKey)
                .compact();
    }

    @Override
    public Map<String, Object> validateToken(String token) {
        try {
            Claims claims = parseClaims(token);

            Map<String, Object> result = new HashMap<>();
            result.put("userId", claims.getSubject());
            result.put("tenantId", claims.get("tenantId", String.class));
            result.put("email", claims.get("email", String.class));
            result.put("roles", claims.get("roles", List.class));
            result.put("type", claims.get("type", String.class));
            result.put("issuedAt", claims.getIssuedAt());
            result.put("expiration", claims.getExpiration());
            return result;
        } catch (Exception e) {
            throw new InvalidTokenException("Invalid token: " + e.getMessage(), e);
        }
    }

    @Override
    public UUID getUserIdFromToken(String token) {
        Claims claims = parseClaims(token);
        return UUID.fromString(claims.getSubject());
    }

    @Override
    public UUID getTenantIdFromToken(String token) {
        Claims claims = parseClaims(token);
        String tenantIdStr = claims.get("tenantId", String.class);
        return UUID.fromString(tenantIdStr);
    }

    @Override
    public boolean isTokenExpired(String token) {
        try {
            Claims claims = parseClaims(token);
            return claims.getExpiration().before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    /**
     * Parses and validates a JWT token, returning its claims.
     * 
     * @param token the JWT token to parse
     * @return the token claims
     * @throws JwtTokenProvider.InvalidTokenException if the token is invalid
     */
    private Claims parseClaims(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(secretKey)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            throw new JwtTokenProvider.InvalidTokenException("Failed to parse token: " + e.getMessage(), e);
        }
    }
}

