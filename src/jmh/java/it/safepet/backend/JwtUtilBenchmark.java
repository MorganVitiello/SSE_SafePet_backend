package it.safepet.backend;

import io.jsonwebtoken.Claims;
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
 * Microbenchmark JMH per i metodi core di JwtUtil:
 * - generateToken: costruzione del payload e firma HMAC-SHA256
 * - validateToken: verifica crittografica della firma e scadenza
 * - extractAllClaims: parsing completo del body JWT
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class JwtUtilBenchmark {

    @Param({"8", "32", "64"})
    public int emailPrefixLen;

    @Param({"PROPRIETARIO", "VETERINARIO"})
    public String roleName;

    private JwtUtil jwtUtil;
    private Long userId;
    private String email;
    private Role role;
    private String token;

    @Setup(Level.Trial)
    public void setup() {
        jwtUtil = new JwtUtil();
        userId = 100L;
        email = buildEmail(emailPrefixLen);
        role = Role.valueOf(roleName);
        token = jwtUtil.generateToken(userId, email, role);
    }

    @Benchmark
    public void generateToken(final Blackhole bh) {
        final String generated = jwtUtil.generateToken(userId, email, role);
        bh.consume(generated);
    }

    @Benchmark
    public void validateToken(final Blackhole bh) {
        final boolean isValid = jwtUtil.validateToken(token);
        bh.consume(isValid);
    }

    @Benchmark
    public void extractAllClaims(final Blackhole bh) {
        final Claims claims = jwtUtil.extractAllClaims(token);
        bh.consume(claims);
    }

    private static String buildEmail(final int len) {
        final StringBuilder sb = new StringBuilder(len + 12);
        for (int i = 0; i < len; i++) {
            sb.append((char) ('a' + (i % 26)));
        }
        sb.append("@safepet.it");
        return sb.toString();
    }
}