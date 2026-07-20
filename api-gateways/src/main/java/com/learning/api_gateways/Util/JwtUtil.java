// JwtUtil generates JWT token signed with secret key

package com.learning.api_gateways.Util;


import io.jsonwebtoken.*;
import io.jsonwebtoken.io.Decoders; // Used to decode Base64 secret key stored in application.yml (Decoded into bytes)
import io.jsonwebtoken.security.Keys;   // Creates secure cryptographic Key object
import lombok.extern.slf4j.Slf4j;   // Automatically creates logger.
import org.springframework.beans.factory.annotation.Value;  // reads value from application.yml
import org.springframework.stereotype.Component;    // Spring automatically creates one object of this class and marks this as bean
import java.security.Key;   // Represents cryptographic key used for signing/verifying JWT
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component  // Spring creates one object
@Slf4j      // Logger is automatically created
public class JwtUtil
{

    @Value("${jwt.secret}")
    private String secret;

    @Value("${jwt.expiration}")
    private Long expiration;

    // getSigningKey — converts secret string to cryptographic Key object used for signing
    private Key getSigningKey() {   // method converts String secret into a Key object
        byte[] keyBytes = Decoders.BASE64.decode(secret);   // cryptographic algorithms work with bytes, not Strings
        return Keys.hmacShaKeyFor(keyBytes);    // Creates secure cryptographic key
    }

    // generateToken — creates JWT token. embeds username and role inside token payload
    // signs it with secret key and sets expiry time
    // This method creates JWT
    public String generateToken(String username, String role)
    {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);   // role stored inside JWT payload

        return Jwts.builder()   // Starts creating JWT.
                .setClaims(claims)     // Adds custom claims (like role) to the token payload
                .setSubject(username)           // username = subject of token
                .setIssuedAt(new Date())        // when token was created
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)    //
                .compact(); // Converts everything into compact JWT string.
    }

    // validateToken — checks two things:
    // 1. Signature is valid (token not tampered)
    // 2. Token is not expired
    // This method checks whether JWT is valid or not.
    public boolean validateToken(String token)
    {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())     // Uses same secret key that was used while generating JWT
                    .build()    // Creates parser object - convert it into structured, logical format or Java object
                    .parseClaimsJws(token);     // token is converted into Claims.
            return true;
        } catch (ExpiredJwtException e) {
            log.error("JWT token is expired: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            log.error("JWT token is unsupported: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("JWT token is malformed: {}", e.getMessage());
        } catch (SignatureException e) {
            log.error("JWT signature is invalid: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            log.error("JWT claims string is empty: {}", e.getMessage());
        }
        return false;
    }

    // Extract username from token
    public String extractUsername(String token)
    {
        return extractAllClaims(token).getSubject();
    }

    // Extract role from token
    public String extractRole(String token)
    {
        return (String) extractAllClaims(token).get("role");
    }

    // Extract all claims (payload) from token
    private Claims extractAllClaims(String token)
    {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey()) // Uses same secret key that was used while generating JWT
                .build()    // Creates parser object - convert it into structured, logical format or Java object
                .parseClaimsJws(token)  // token is converted into Claims.
                .getBody();     // Returns payload (claims) of token
    }

}
