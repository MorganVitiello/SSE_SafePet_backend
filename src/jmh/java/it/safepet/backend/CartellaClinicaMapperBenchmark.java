package it.safepet.backend;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.model.Patologia;
import it.safepet.backend.gestioneCartellaClinica.model.RecordMedico;
import it.safepet.backend.gestioneCartellaClinica.model.Terapia;
import it.safepet.backend.gestioneCartellaClinica.model.Vaccinazione;
import it.safepet.backend.gestioneCartellaClinica.model.VisitaMedica;
import it.safepet.backend.gestionePet.model.Pet;
import it.safepet.backend.gestioneUtente.model.Veterinario;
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
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * Microbenchmark JMH per la logica di aggregazione e classificazione polimorfica
 * della cartella clinica (buildCartellaClinicaDTO in GestioneCartellaClinicaServiceImpl),
 * invocata in getDettaglioPet, visualizzaDettagliPaziente e getCartellaClinica.
 */
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 3, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Measurement(iterations = 5, time = 300, timeUnit = TimeUnit.MILLISECONDS)
@Fork(1)
@State(Scope.Thread)
public class CartellaClinicaMapperBenchmark {

    /**
     * Numero di record per ciascuna delle 4 sottoclassi di RecordMedico
     * (Totale elementi nella lista = recordsPerType * 4).
     */
    @Param({"1", "10", "50"})
    public int recordsPerType;

    private List<RecordMedico> mixedRecords;

    @Setup(Level.Trial)
    public void setup() {
        final Pet pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rocky");

        final Veterinario vet = new Veterinario();
        vet.setId(10L);
        vet.setNome("Simone");
        vet.setCognome("Cimmino");

        final LocalDate date = LocalDate.of(2025, 3, 15);
        mixedRecords = new ArrayList<>(recordsPerType * 4);

        for (int i = 0; i < recordsPerType; i++) {
            final Vaccinazione v = new Vaccinazione();
            v.setId((long) i);
            v.setNome("Nobivac_" + i);
            v.setPet(pet);
            v.setVeterinario(vet);
            v.setTipologia("Polivalente");
            v.setDataDiSomministrazione(date);
            v.setDoseSomministrata(1.5f);
            v.setViaDiSomministrazione(Vaccinazione.Somministrazione.SOTTOCUTANEA);
            v.setEffettiCollaterali("Nessuno");
            v.setRichiamoPrevisto(date.plusYears(1));
            mixedRecords.add(v);

            final VisitaMedica vm = new VisitaMedica();
            vm.setId((long) (1000 + i));
            vm.setNome("Controllo_" + i);
            vm.setPet(pet);
            vm.setVeterinario(vet);
            vm.setDescrizione("Visita generale di controllo");
            vm.setData(date);
            vm.setReferto(null);
            mixedRecords.add(vm);

            final Patologia p = new Patologia();
            p.setId((long) (2000 + i));
            p.setNome("Dermatite_" + i);
            p.setPet(pet);
            p.setVeterinario(vet);
            p.setDataDiDiagnosi(date);
            p.setSintomiOsservati("Arrossamento");
            p.setDiagnosi("Dermatite atopica");
            p.setTrattamento("Antistaminico");
            mixedRecords.add(p);

            final Terapia t = new Terapia();
            t.setId((long) (3000 + i));
            t.setNome("Terapia_" + i);
            t.setPet(pet);
            t.setVeterinario(vet);
            t.setFormaFarmaceutica("Compresse");
            t.setDosaggio("50mg");
            t.setPosologia("1 al giorno");
            t.setViaDiSomministrazione("Orale");
            t.setDurata("7 giorni");
            t.setFrequenza("Ogni 24h");
            t.setMotivo("Infiammazione");
            mixedRecords.add(t);
        }

        Collections.shuffle(mixedRecords, new Random(42));
    }

    /**
     * Logica attuale di buildCartellaClinicaDTO:
     * Itera sulla lista polimorfica RecordMedico, classifica ogni elemento tramite
     * instanceof e invoca i metodi statici .from(...) di conversione DTO.
     */
    @Benchmark
    public void buildCartellaClinicaDTO_baseline(final Blackhole bh) {
        final CartellaClinicaResponseDTO dto = new CartellaClinicaResponseDTO(
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>()
        );

        for (final RecordMedico record : mixedRecords) {
            if (record instanceof Vaccinazione) {
                dto.getVaccinazioni().add(VaccinazioneResponseDTO.from((Vaccinazione) record));
            } else if (record instanceof VisitaMedica) {
                dto.getVisiteMediche().add(VisitaMedicaResponseDTO.from((VisitaMedica) record));
            } else if (record instanceof Patologia) {
                dto.getPatologie().add(PatologiaResponseDTO.from((Patologia) record));
            } else if (record instanceof Terapia) {
                dto.getTerapie().add(TerapiaResponseDTO.from((Terapia) record));
            }
        }
        bh.consume(dto);
    }

    /**
     * Variante con pre-allocazione della capacità delle ArrayList in base alla dimensione
     * attesa e pattern matching for instanceof (Java 21) per evitare ridimensionamenti
     * dinamici degli array interni.
     */
    @Benchmark
    public void buildCartellaClinicaDTO_preallocatedLists(final Blackhole bh) {
        final int expectedPerType = mixedRecords.size() / 4 + 1;
        final CartellaClinicaResponseDTO dto = new CartellaClinicaResponseDTO(
                new ArrayList<>(expectedPerType),
                new ArrayList<>(expectedPerType),
                new ArrayList<>(expectedPerType),
                new ArrayList<>(expectedPerType)
        );

        for (final RecordMedico record : mixedRecords) {
            if (record instanceof Vaccinazione v) {
                dto.getVaccinazioni().add(VaccinazioneResponseDTO.from(v));
            } else if (record instanceof VisitaMedica vm) {
                dto.getVisiteMediche().add(VisitaMedicaResponseDTO.from(vm));
            } else if (record instanceof Patologia p) {
                dto.getPatologie().add(PatologiaResponseDTO.from(p));
            } else if (record instanceof Terapia t) {
                dto.getTerapie().add(TerapiaResponseDTO.from(t));
            }
        }
        bh.consume(dto);
    }
}
