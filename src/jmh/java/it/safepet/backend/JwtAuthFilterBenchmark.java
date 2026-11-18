package it.safepet.backend;

import io.jsonwebtoken.Claims;
import it.safepet.backend.autenticazione.jwt.AuthContext;
import it.safepet.backend.autenticazione.jwt.AuthenticatedUser;
import it.safepet.backend.autenticazione.jwt.JwtUtil;
import it.safepet.backend.autenticazione.jwt.Role;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

/**
 * Misura la logica interna di JwtAuthFilter:
 * - Estrazione header Bearer, validazione token, lettura claims e popolamento AuthContext.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class JwtAuthFilterBenchmark {

    @Param({"16", "64"})
    public int emailLen;

    private JwtUtil jwtUtil;
    private String authHeader;

    @Setup(Level.Trial)
    public void setup() {
        jwtUtil = new JwtUtil();
        final StringBuilder sb = new StringBuilder(emailLen + 12);
        for (int i = 0; i < emailLen; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        sb.append("@safepet.it");
        final String token = jwtUtil.generateToken(1L, sb.toString(), Role.PROPRIETARIO);
        authHeader = "Bearer " + token;
    }

    /**
     * Sequenza attuale in JwtAuthFilter:
     * substring(7) -> validateToken -> getId -> getEmail -> getRole -> AuthContext.
     */
    @Benchmark
    public void filter_baselineMultiParse(final Blackhole bh) {
        final String token = authHeader.substring(7);
        if (jwtUtil.validateToken(token)) {
            final Long userId = jwtUtil.getId(token);
            final String email = jwtUtil.getEmail(token);
            final Role role = jwtUtil.getRole(token);
            final AuthenticatedUser user = new AuthenticatedUser(userId, email, role);
            AuthContext.setCurrentUser(user);
            bh.consume(AuthContext.getCurrentUser());
            AuthContext.clear();
        }
    }

    /**
     * Variante con singolo parsing dei Claims.
     */
    @Benchmark
    public void filter_singleClaimsParse(final Blackhole bh) {
        final String token = authHeader.substring(7);
        try {
            final Claims claims = jwtUtil.extractAllClaims(token);
            final Long userId = claims.get("id", Long.class);
            final String email = claims.get("email", String.class);
            final Role role = Role.valueOf(claims.get("role", String.class));
            final AuthenticatedUser user = new AuthenticatedUser(userId, email, role);
            AuthContext.setCurrentUser(user);
            bh.consume(AuthContext.getCurrentUser());
        } finally {
            AuthContext.clear();
        }
    }
}