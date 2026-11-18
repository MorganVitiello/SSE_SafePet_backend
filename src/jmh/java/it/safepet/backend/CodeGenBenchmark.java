package it.safepet.backend;

import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.security.SecureRandom;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH per la generazione codici (GestionePazienteServiceImpl).
 * Confronta l'algoritmo attuale (che istanzia new SecureRandom() a ogni chiamata)
 * con una versione ottimizzata che riusa una singola istanza sicura.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class CodeGenBenchmark {

    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private SecureRandom sharedSecureRandom;

    @Setup(Level.Trial)
    public void setup() {
        sharedSecureRandom = new SecureRandom();
    }

    /**
     * BASELINE (Logica esatta di GestionePazienteServiceImpl.generaCodice):
     * Soffre dell'antipattern di re-istanziazione di new SecureRandom() ad ogni chiamata.
     */
    @Benchmark
    public void baseline_generaCodice(final Blackhole bh) {
        final SecureRandom random = new SecureRandom();
        final StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 3; i++) {
            final int index = random.nextInt(LETTERS.length());
            sb.append(LETTERS.charAt(index));
        }
        for (int i = 0; i < 5; i++) {
            final int digit = random.nextInt(10);
            sb.append(digit);
        }
        bh.consume(sb.toString());
    }

    /**
     * OTTIMIZZATO: Riuso di SecureRandom + char[] di dimensione fissa 8.
     * Evita la reinizializzazione del PRNG crittografico e l'allocazione dello StringBuilder.
     */
    @Benchmark
    public void optimized_generaCodice(final Blackhole bh) {
        final char[] buf = new char[8];
        for (int i = 0; i < 3; i++) {
            buf[i] = LETTERS.charAt(sharedSecureRandom.nextInt(LETTERS.length()));
        }
        for (int i = 3; i < 8; i++) {
            buf[i] = (char) ('0' + sharedSecureRandom.nextInt(10));
        }
        bh.consume(new String(buf));
    }
}