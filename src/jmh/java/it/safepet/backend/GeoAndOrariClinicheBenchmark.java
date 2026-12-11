package it.safepet.backend;

import it.safepet.backend.reportCliniche.model.Clinica;
import it.safepet.backend.reportCliniche.model.OrarioDiApertura;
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

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH per gli algoritmi geospaziali e temporali (GeoAndOrariCliniche).
 * Misura in isolamento le performance del calcolo della distanza sferica (Haversine)
 * e la verifica degli orari di apertura, evitando di invocare direttamente il Service.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class GeoAndOrariClinicheBenchmark {

    @Param({"20", "120", "500"})
    public int clinicsCount;

    private List<Clinica> cliniche;
    private double userLat;
    private double userLon;
    private ZoneId zoneId;

    // Variabili pre-calcolate per la versione ottimizzata (per rimuovere I/O dell'orologio OS)
    private ZonedDateTime fixedNowZdt;
    private OrarioDiApertura.Giorno fixedToday;
    private LocalTime fixedNow;

    @Setup(Level.Trial)
    public void setup() {
        // Evitiamo il constant folding del compilatore separando i valori costanti nello @State
        userLat = 40.773081;
        userLon = 14.797424;
        zoneId = ZoneId.systemDefault();

        final Random rnd = new Random(42);
        cliniche = new ArrayList<>(clinicsCount);

        for (int i = 0; i < clinicsCount; i++) {
            final double lat = 40.0 + rnd.nextDouble() * 2.0;
            final double lon = 14.0 + rnd.nextDouble() * 2.0;
            final Clinica c = new Clinica("Clinica_" + i, "Via Test " + i, "0891234567", lat, lon);
            c.setId((long) (i + 1));

            // DETERMINISMO: aperto24h = true garantisce che la clinica passi il filtro
            // indipendentemente dall'orario reale in cui il server lancia il benchmark
            final boolean h24 = true;
            for (final OrarioDiApertura.Giorno g : OrarioDiApertura.Giorno.values()) {
                c.getOrariApertura().add(
                        new OrarioDiApertura(g, LocalTime.MIN, LocalTime.MAX, h24, c)
                );
            }
            cliniche.add(c);
        }

        // Cache temporale calcolata una sola volta per la versione ottimizzata
        fixedNowZdt = ZonedDateTime.now().withZoneSameInstant(zoneId);
        fixedToday = mapDayOfWeek(fixedNowZdt.getDayOfWeek());
        fixedNow = fixedNowZdt.toLocalTime();
    }

    /**
     * BASELINE: Replica esatta della pipeline in ReportClinicheServiceImpl.
     * Soffre del ricalcolo di ZonedDateTime.now() all'interno del loop per ogni clinica.
     */
    @Benchmark
    public void baseline_filterAndSort(final Blackhole bh) {
        final List<Clinica> top5 = cliniche.stream()
                .filter(this::baselineIsClinicaAperta)
                .map(c -> new AbstractMap.SimpleEntry<>(
                        c, baselineHaversineKm(userLat, userLon, c.getLatitudine(), c.getLongitudine())
                ))
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
        bh.consume(top5);
    }

    /**
     * OTTIMIZZATO: Utilizza i valori temporali estratti una sola volta all'avvio.
     */
    @Benchmark
    public void optimized_precomputedTimeAndRankTop5(final Blackhole bh) {
        final List<Clinica> top5 = cliniche.stream()
                .filter(c -> isOpenFast(c, fixedToday, fixedNow))
                .map(c -> new AbstractMap.SimpleEntry<>(
                        c, baselineHaversineKm(userLat, userLon, c.getLatitudine(), c.getLongitudine())
                ))
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();
        bh.consume(top5);
    }

    // --- REPLICA DEI METODI ALGORITMICI ORIGINALI IN MEMORIA ---

    private double baselineHaversineKm(final double lat1, final double lon1, final double lat2, final double lon2) {
        final double R = 6371.0;
        final double dLat = Math.toRadians(lat2 - lat1);
        final double dLon = Math.toRadians(lon2 - lon1);
        final double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        final double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private boolean baselineIsClinicaAperta(final Clinica c) {
        final ZonedDateTime nowZdt = ZonedDateTime.now().withZoneSameInstant(zoneId);
        final DayOfWeek dow = nowZdt.getDayOfWeek();
        final LocalTime now = nowZdt.toLocalTime();

        final List<OrarioDiApertura> orari = c.getOrariApertura();
        if (orari.isEmpty()) return false;

        for (final OrarioDiApertura o : orari) {
            if (o.getGiorno() != mapDayOfWeek(dow)) continue;
            if (Boolean.TRUE.equals(o.getAperto24h())) return true;

            final LocalTime apertura = o.getOrarioApertura();
            final LocalTime chiusura = o.getOrarioChiusura();
            if (chiusura.isAfter(apertura)) {
                if (!now.isBefore(apertura) && now.isBefore(chiusura)) return true;
            } else {
                if (!now.isBefore(apertura) || now.isBefore(chiusura)) return true;
            }
        }
        return false;
    }

    // --- OTTIMIZZAZIONI ---

    private static boolean isOpenFast(final Clinica c, final OrarioDiApertura.Giorno today, final LocalTime now) {
        for (final OrarioDiApertura o : c.getOrariApertura()) {
            if (o.getGiorno() == today) {
                if (Boolean.TRUE.equals(o.getAperto24h())) return true;
                final LocalTime apertura = o.getOrarioApertura();
                final LocalTime chiusura = o.getOrarioChiusura();
                return chiusura.isAfter(apertura)
                        ? (!now.isBefore(apertura) && now.isBefore(chiusura))
                        : (!now.isBefore(apertura) || now.isBefore(chiusura));
            }
        }
        return false;
    }

    private static OrarioDiApertura.Giorno mapDayOfWeek(final DayOfWeek dow) {
        return switch (dow) {
            case MONDAY -> OrarioDiApertura.Giorno.LUNEDI;
            case TUESDAY -> OrarioDiApertura.Giorno.MARTEDI;
            case WEDNESDAY -> OrarioDiApertura.Giorno.MERCOLEDI;
            case THURSDAY -> OrarioDiApertura.Giorno.GIOVEDI;
            case FRIDAY -> OrarioDiApertura.Giorno.VENERDI;
            case SATURDAY -> OrarioDiApertura.Giorno.SABATO;
            case SUNDAY -> OrarioDiApertura.Giorno.DOMENICA;
        };
    }
}