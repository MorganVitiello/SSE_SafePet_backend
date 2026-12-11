package it.safepet.backend.autenticazione.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;

@Component
public class JwtUtil {
    private static final String SECRET = "thisIsASecretKeyThatIsLongEnoughForHmacSha256";
    private static final long EXPIRATION_MS = 3600_000; // 1h

    private final SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes());
    private final JwtParser jwtParser = Jwts.parserBuilder().setSigningKey(key).build();

    // Generazione token con informazioni extra
    public String generateToken(final Long id, final String email, final Role role) {
        final Date now = new Date();
        final Date expiry = new Date(now.getTime() + EXPIRATION_MS);

        return Jwts.builder()
                .setSubject(email)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .addClaims(Map.of(
                        "id", id,
                        "email", email,
                        "role", role.name()
                ))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean validateToken(final String token) {
        try {
            jwtParser.parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    // Estrae i claims
    public Claims extractAllClaims(final String token) {
        return jwtParser.parseClaimsJws(token).getBody();
    }

    // Recupera dati singoli
    public Long getId(final String token) {
        return extractAllClaims(token).get("id", Long.class);
    }

    public String getEmail(final String token) {
        return extractAllClaims(token).get("email", String.class);
    }

    public Role getRole(final String token) {
        final String roleStr = extractAllClaims(token).get("role", String.class);
        return Role.valueOf(roleStr); // converte stringa in enum
    }

    public boolean isExpired(final String token) {
        return extractAllClaims(token).getExpiration().before(new Date());
    }
}
