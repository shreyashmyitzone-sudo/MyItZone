package com.myitzone.config;

import com.myitzone.entity.*;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.function.Function;

@Component
public class JwtUtil {

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration-ms}")
    private long expirationMs;

    // -------------------- TOKEN GENERATION --------------------

    // Generic token generator for normal User
    public String generateToken(User user) {
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("role", user.getRole().name())
                .claim("companyId", user.getCompany() != null ? user.getCompany().getId() : null)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // SuperAdminOne
    public String generateToken(SuperAdminOne superAdmin) {
        return Jwts.builder()
                .setSubject(superAdmin.getUsername())
                .claim("role", superAdmin.getRole().name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // SuperAdminTwo (basic)
// SuperAdminTwo token (can access all companies)
    public String generateToken(SuperAdminTwo sa2) {
        return Jwts.builder()
                .setSubject(sa2.getUsername())
                .claim("role", Role.SUPER_ADMIN_TWO.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // SuperAdminTwo (company-specific login)
    public String generateTokenWithCompany(SuperAdminTwo sa2, String companySlug) {
        return Jwts.builder()
                .setSubject(sa2.getUsername())
                .claim("role", Role.SUPER_ADMIN_TWO.name())
                .claim("companySlug", companySlug)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // CompanyRepresentative
    public String generateToken(CompanyRepresentative rep) {
        return Jwts.builder()
                .setSubject(rep.getEmail())   // use email
                .claim("role", Role.COMPANY_REPRESENTATIVE.name())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // CompanyAdmin
    public String generateTokenForCompanyAdmin(CompanyAdmin admin) {
        return Jwts.builder()
                .setSubject(admin.getUsername())
                .claim("role", admin.getRole().name())
                .claim("companyId", admin.getCompany() != null ? admin.getCompany().getId() : null)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // Generic helper if you just want username + role
    public String generateToken(String username, String role) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMs))
                .signWith(Keys.hmacShaKeyFor(secret.getBytes()))
                .compact();
    }

    // -------------------- CLAIM EXTRACTION --------------------

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        return extractClaim(token, claims -> claims.get("role", String.class));
    }

    public String extractCompanySlug(String token) {
        return extractClaim(token, claims -> claims.get("companySlug", String.class));
    }

    public Long extractCompanyId(String token) {
        return extractClaim(token, claims -> claims.get("companyId", Long.class));
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(Keys.hmacShaKeyFor(secret.getBytes()))
                .build()
                .parseClaimsJws(token)
                .getBody();
        return resolver.apply(claims);
    }

    public boolean isTokenValid(String token, String username) {
        String extracted = extractUsername(token);
        return (extracted.equals(username) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        Date exp = extractClaim(token, Claims::getExpiration);
        return exp.before(new Date());
    }
}
