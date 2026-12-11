package it.safepet.backend;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCondivisioneDati.dto.CondivisioneDatiPetResponseDTO;
import it.safepet.backend.gestionePet.dto.PetResponseDTO;
import it.safepet.backend.gestioneUtente.dto.ProprietarioResponseDTO;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH per la generazione stringhe HTML del Libretto Sanitario.
 * Isola il puro costo computazionale in RAM della costruzione delle tabelle,
 * eliminando il collo di bottiglia dell'I/O (lettura logo da disco).
 *
 * Confronta:
 * 1) Baseline: Concatenazione righe HTML con Stream.reduce("", String::concat) (O(N^2)).
 * 2) Variante Ottimizzata: StringBuilder pre-allocato con ciclo for (O(N)).
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class LibrettoPetHtmlBuilderBenchmark {

    @Param({"1", "10", "50"})
    public int recordsCount;

    private CondivisioneDatiPetResponseDTO dto;
    private String cachedLogoDataUrl;

    @Setup(Level.Trial)
    public void setup() {
        // Simuliamo il Base64 pre-caricato per misurare SOLO l'assemblaggio HTML
        cachedLogoDataUrl = "data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mNkYAAAAAYAAjCB0C8AAAAASUVORK5CYII=";
        dto = buildDeterministicDto(recordsCount);
    }

    /**
     * BASELINE: Replica della logica algoritmica attuale di SafePet.
     * Concatena le stringhe tramite Stream.reduce("", String::concat).
     */
    @Benchmark
    public void baseline_streamReduce(final Blackhole bh) {
        final CartellaClinicaResponseDTO cartella = dto.getCartellaClinica();

        final String vaccinazioni = cartella.getVaccinazioni().stream()
                .map(v -> "<tr><td>" + v.getNomeVaccino() + "</td><td>" + v.getDataDiSomministrazione() + "</td><td>"
                        + v.getRichiamoPrevisto() + "</td><td>" + v.getTipologia() + "</td></tr>")
                .reduce("", String::concat);

        final String patologie = cartella.getPatologie().stream()
                .map(p -> "<tr><td>" + p.getNome() + "</td><td>" + p.getDataDiDiagnosi() + "</td><td>" + p.getSintomiOsservati()
                        + "</td></tr>")
                .reduce("", String::concat);

        final String terapie = cartella.getTerapie().stream()
                .map(t -> "<tr><td>" + t.getNome() + "</td><td>" + t.getDurata() + "</td><td>" + t.getFormaFarmaceutica()
                        + "</td><td>" + t.getViaDiSomministrazione() + "</td><td>" + t.getFrequenza() + "</td></tr>" )
                .reduce("", String::concat);

        final String visite = cartella.getVisiteMediche().stream()
                .map(v -> "<tr><td>" + v.getNome() + "</td><td>" + v.getData() + "</td></tr>")
                .reduce("", String::concat);

        final String html = formatTemplate(cachedLogoDataUrl, dto, vaccinazioni, patologie, terapie, visite);
        bh.consume(html);
    }

    /**
     * OTTIMIZZATO: Uso di StringBuilder con ciclo for.
     * Abbassa drasticamente le allocazioni nell'Heap (complessità O(N) anziché O(N^2)).
     */
    @Benchmark
    public void optimized_stringBuilder(final Blackhole bh) {
        final CartellaClinicaResponseDTO cartella = dto.getCartellaClinica();

        final StringBuilder sbVaccini = new StringBuilder(recordsCount * 96);
        for (final VaccinazioneResponseDTO v : cartella.getVaccinazioni()) {
            sbVaccini.append("<tr><td>").append(v.getNomeVaccino()).append("</td><td>").append(v.getDataDiSomministrazione())
                    .append("</td><td>").append(v.getRichiamoPrevisto()).append("</td><td>").append(v.getTipologia()).append("</td></tr>");
        }

        final StringBuilder sbPatologie = new StringBuilder(recordsCount * 80);
        for (final PatologiaResponseDTO p : cartella.getPatologie()) {
            sbPatologie.append("<tr><td>").append(p.getNome()).append("</td><td>").append(p.getDataDiDiagnosi())
                    .append("</td><td>").append(p.getSintomiOsservati()).append("</td></tr>");
        }

        final StringBuilder sbTerapie = new StringBuilder(recordsCount * 110);
        for (final TerapiaResponseDTO t : cartella.getTerapie()) {
            sbTerapie.append("<tr><td>").append(t.getNome()).append("</td><td>").append(t.getDurata())
                    .append("</td><td>").append(t.getFormaFarmaceutica()).append("</td><td>").append(t.getViaDiSomministrazione())
                    .append("</td><td>").append(t.getFrequenza()).append("</td></tr>");
        }

        final StringBuilder sbVisite = new StringBuilder(recordsCount * 64);
        for (final VisitaMedicaResponseDTO v : cartella.getVisiteMediche()) {
            sbVisite.append("<tr><td>").append(v.getNome()).append("</td><td>").append(v.getData()).append("</td></tr>");
        }

        final String html = formatTemplate(cachedLogoDataUrl, dto, sbVaccini.toString(), sbPatologie.toString(), sbTerapie.toString(), sbVisite.toString());
        bh.consume(html);
    }

    // ----------------- Helpers -----------------

    private static CondivisioneDatiPetResponseDTO buildDeterministicDto(final int count) {
        final ProprietarioResponseDTO prop = new ProprietarioResponseDTO("Gianni", "Angel", "g@e.com", "333", "Via");
        final PetResponseDTO pet = new PetResponseDTO(1L, "Rocky", "Cane", LocalDate.now(), 28.5, "M", true, "G", "985", "M", null);

        final List<VisitaMedicaResponseDTO> visite = new ArrayList<>(count);
        final List<PatologiaResponseDTO> patologie = new ArrayList<>(count);
        final List<TerapiaResponseDTO> terapie = new ArrayList<>(count);
        final List<VaccinazioneResponseDTO> vaccini = new ArrayList<>(count);
        final LocalDate fd = LocalDate.now();

        for (int i = 0; i < count; i++) {
            visite.add(new VisitaMedicaResponseDTO(1L, "V", 1L, 1L, "D", "Vet", "P", fd));
            patologie.add(new PatologiaResponseDTO(1L, "P", fd, "S", "D", "T", 1L, 1L, "Vet"));
            terapie.add(new TerapiaResponseDTO(1L, "T", 1L, 1L, "F", "D", "P", "V", "D", "F", "M", "Vet"));
            vaccini.add(new VaccinazioneResponseDTO(1L, "V", 1L, 1L, "T", fd, 1.0f, "S", "E", fd, "Vet"));
        }
        return new CondivisioneDatiPetResponseDTO(prop, pet, new CartellaClinicaResponseDTO(visite, patologie, terapie, vaccini));
    }

    private static String formatTemplate(String logoSrc, CondivisioneDatiPetResponseDTO d, String v, String p, String t, String vi) {
        return """
        <html>
        <head><meta charset="UTF-8"/></head>
        <body>
            <div class="header-logo"><img src="%s" alt="SafePet Logo" /></div>
            <h1> Scheda Anagrafica Pet: %s </h1>
            <table>
                <tr><th>Specie</th><td>%s</td></tr>
                <tr><th>Razza</th><td>%s</td></tr>
                <tr><th>Sesso</th><td>%s</td></tr>
                <tr><th>Data Nascita</th><td>%s</td></tr>
                <tr><th>Peso</th><td>%s kg</td></tr>
                <tr><th>Colore Mantello</th><td>%s</td></tr>
                <tr><th>Microchip</th><td>%s</td></tr>
                <tr><th>Sterilizzato</th><td>%s</td></tr>
            </table>
            <div class="box">
                <p>%s %s - %s - %s - %s</p>
            </div>
            <table>%s</table>
            <table>%s</table>
            <table>%s</table>
            <table>%s</table>
        </body>
        </html>
        """.formatted(
                logoSrc,
                d.getPet().getNome(),
                d.getPet().getSpecie(),
                d.getPet().getRazza(),
                d.getPet().getSesso(),
                d.getPet().getDataNascita(),
                d.getPet().getPeso(),
                d.getPet().getColoreMantello(),
                d.getPet().getMicrochip(),
                Boolean.TRUE.equals(d.getPet().getSterilizzato()) ? "Sì" : "No",
                d.getProprietario().getNome(),
                d.getProprietario().getCognome(),
                d.getProprietario().getEmail(),
                d.getProprietario().getTelefono(),
                d.getProprietario().getIndirizzo(),
                v, p, t, vi
        );
    }
}