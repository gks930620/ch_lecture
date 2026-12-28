package com.shop.goods.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * JWT 생성/검증 유틸. (spring_csr_jwt_access_refresh 강의의 JwtUtil과 같은 구조, jjwt 0.12.x API)
 */
@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.expiration_access}")
    private long expirationAccess;

    @Value("${jwt.expiration_refresh}")
    private long expirationRefresh;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes()); // HMAC 알고리즘일 때는 SecretKey로 return
    }

    // Access Token 생성
    public String createAccessToken(String username) {
        return Jwts.builder()
            .subject(username)
            .claim("token_type", "access")   // access/refresh 타입 구분용
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationAccess))
            .signWith(getSigningKey())
            .compact();
    }

    // Refresh Token 생성
    public String createRefreshToken(String username) {
        return Jwts.builder()
            .subject(username)
            // jti(토큰 고유번호): 시각은 초 단위라, 없으면 같은 초에 만든 토큰이 완전히 똑같아져 DB unique 제약에 걸린다
            .id(UUID.randomUUID().toString())
            .claim("token_type", "refresh")
            .issuedAt(new Date())
            .expiration(new Date(System.currentTimeMillis() + expirationRefresh))
            .signWith(getSigningKey())
            .compact();
    }

    // 토큰에서 username 추출
    public String extractUsername(String token) {
        return Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload()
            .getSubject();
    }

    // 토큰 유효성 확인. 코드상 문제가 없다면 보통 만료됐을 때 false
    public boolean validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())   // 서명 검증
                .build()
                .parseSignedClaims(token)
                .getPayload();
            Date expiration = claims.getExpiration();
            return expiration.after(new Date()); // 만료 시간이 현재보다 뒤에 있어야 유효
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // 토큰에서 token_type 클레임 추출 (만료된 토큰이어도 타입은 return)
    public String getTokenType(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return claims.get("token_type", String.class);
        } catch (ExpiredJwtException e) {
            Claims claims = e.getClaims();
            return claims != null ? claims.get("token_type", String.class) : null;
        } catch (JwtException | IllegalArgumentException e) { // 변조, 잘못된 형식 등
            return null;
        }
    }
}
