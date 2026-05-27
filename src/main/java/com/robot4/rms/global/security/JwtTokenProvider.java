package com.robot4.rms.global.security;

import com.robot4.rms.account.entity.AccountUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Component
public class JwtTokenProvider {

    private static final String TOKEN_TYPE_ACCESS = "ACCESS";
    private static final String TOKEN_TYPE_REFRESH = "REFRESH";

    private final SecretKey secretKey;
    private final long accessTokenValiditySeconds;
    private final long refreshTokenValiditySeconds;

    public JwtTokenProvider(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.access-token-validity-seconds}") long accessTokenValiditySeconds,
            @Value("${jwt.refresh-token-validity-seconds}") long refreshTokenValiditySeconds
    ) {
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenValiditySeconds = accessTokenValiditySeconds;
        this.refreshTokenValiditySeconds = refreshTokenValiditySeconds;
    }

    public String createAccessToken(AccountUser accountUser) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + accessTokenValiditySeconds * 1000);

        return Jwts.builder()
                .subject(accountUser.getLoginId())
                .claim("tokenType", TOKEN_TYPE_ACCESS)
                .claim("accountId", accountUser.getAccountId())
                .claim("loginId", accountUser.getLoginId())
                .claim("accountName", accountUser.getAccountName())
                .claim("organizationTypeCd", accountUser.getOrganizationTypeCd())
                .claim("organizationId", accountUser.getOrganizationId())
                .claim("roleCd", accountUser.getRoleCd())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public String createRefreshToken(AccountUser accountUser) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshTokenValiditySeconds * 1000);

        return Jwts.builder()
                .subject(accountUser.getLoginId())
                .claim("tokenType", TOKEN_TYPE_REFRESH)
                .claim("accountId", accountUser.getAccountId())
                .claim("loginId", accountUser.getLoginId())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey, Jwts.SIG.HS256)
                .compact();
    }

    public boolean validateAccessToken(String token) {
        return validateToken(token) && TOKEN_TYPE_ACCESS.equals(getTokenType(token));
    }

    public boolean validateRefreshToken(String token) {
        return validateToken(token) && TOKEN_TYPE_REFRESH.equals(getTokenType(token));
    }

    public boolean validateToken(String token) {
        try {
            Claims claims = parseClaims(token);
            Date expiration = claims.getExpiration();

            return expiration != null && expiration.after(new Date());
        } catch (Exception e) {
            return false;
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseClaims(token);

        String roleCd = claims.get("roleCd", String.class);

        LoginAccount loginAccount = new LoginAccount(
                claims.get("accountId", Long.class),
                claims.get("loginId", String.class),
                claims.get("accountName", String.class),
                claims.get("organizationTypeCd", String.class),
                claims.get("organizationId", Integer.class),
                roleCd
        );

        List<SimpleGrantedAuthority> authorities =
                List.of(new SimpleGrantedAuthority(roleCd));

        return new UsernamePasswordAuthenticationToken(
                loginAccount,
                null,
                authorities
        );
    }

    public Long getAccountId(String token) {
        Claims claims = parseClaims(token);
        return claims.get("accountId", Long.class);
    }

    public LocalDateTime getExpiration(String token) {
        Claims claims = parseClaims(token);
        Date expiration = claims.getExpiration();

        return LocalDateTime.ofInstant(
                expiration.toInstant(),
                ZoneId.systemDefault()
        );
    }

    private String getTokenType(String token) {
        Claims claims = parseClaims(token);
        return claims.get("tokenType", String.class);
    }

    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}