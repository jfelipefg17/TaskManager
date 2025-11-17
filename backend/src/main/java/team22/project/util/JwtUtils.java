 package team22.project.util;

 import io.jsonwebtoken.*;
 import io.jsonwebtoken.security.Keys;
 import org.springframework.beans.factory.annotation.Value;
 import org.springframework.stereotype.Component;

 import java.security.Key;
 import java.util.Date;

 /**
  * Utility component for JWT lifecycle management: creation, extraction, and validation.
  * Connections: Used by JwtAuthFilter for token validation and by authentication controllers for token generation.
  */
 @Component
 public class JwtUtils {

     @Value("${jwt.secret}")  // Load from application.properties
     private String jwtSecret;

     @Value("${jwt.expirationMs:86400000}")  // Default 24 hours
     private long jwtExpirationMs;

     /**
      * Gets the signing key from the secret.
      * @return The Key for signing.
      */
     private Key getSigningKey() {
         return Keys.hmacShaKeyFor(jwtSecret.getBytes());
     }

     /**
      * Generates a JWT token.
      * @param username The username to embed as subject.
      * @return The JWT string.
      */
     public String generateJwtToken(String username) {
         return Jwts.builder()
                 .setSubject(username)
                 .setIssuedAt(new Date())
                 .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                 .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                 .compact();
     }

     /**
      * Extracts username from JWT.
      * @param token The JWT string.
      * @return The username.
      */
     public String getUserNameFromJwtToken(String token) {
         return Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
                 .parseClaimsJws(token)
                 .getBody()
                 .getSubject();
     }

     /**
      * Validates the JWT.
      * @param token The JWT string.
      * @param username The expected username.
      * @return True if valid.
      */
     public boolean validateJwtToken(String token, String username) {
         try {
             Claims claims = Jwts.parserBuilder().setSigningKey(getSigningKey()).build()
                     .parseClaimsJws(token)
                     .getBody();
             return claims.getSubject().equals(username) && !claims.getExpiration().before(new Date());
         } catch (JwtException e) {
             return false;
         }
     }
 }