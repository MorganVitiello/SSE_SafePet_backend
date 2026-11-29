package it.safepet.backend.reportCliniche.service;

import it.safepet.backend.gestioneRecensioni.repository.RecensioneRepository;
import it.safepet.backend.gestioneUtente.repository.VeterinarioRepository;
import it.safepet.backend.reportCliniche.dto.ElencoResponseDTO;
import it.safepet.backend.reportCliniche.dto.InfoClinicheDTO;
import it.safepet.backend.reportCliniche.dto.OrariClinicaResponseDTO;
import it.safepet.backend.reportCliniche.model.Clinica;
import it.safepet.backend.reportCliniche.model.OrarioDiApertura;
import it.safepet.backend.reportCliniche.repository.ClinicaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.AbstractMap;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Validated
public class ReportClinicheServiceImpl implements ReportClinicheService {
    private static final ReviewStats EMPTY_STATS = new ReviewStats(0, 0.0);

    private final VeterinarioRepository veterinarioRepository;
    private final ClinicaRepository clinicaRepository;
    private final RecensioneRepository recensioneRepository;
    private final Clock clock;
    private final ZoneId zoneId;

    private record ReviewStats(int count, double avg) { }

    public ReportClinicheServiceImpl(final VeterinarioRepository vetRepo,
                                     final ClinicaRepository clinRepo,
                                     final RecensioneRepository recRepo) {
        this.veterinarioRepository = vetRepo;
        this.clinicaRepository = clinRepo;
        this.recensioneRepository = recRepo;
        this.clock = Clock.systemDefaultZone();
        this.zoneId = ZoneId.systemDefault();
    }

    @Transactional(readOnly = true)
    @Override
    public List<ElencoResponseDTO> visualizzaElencoVeterinari() {
        final List<ElencoResponseDTO> elenco = veterinarioRepository.findElencoVeterinariConMedia();
        for (final ElencoResponseDTO dto : elenco) {
            if (dto.getMediaRecensioni() == null) {
                dto.setMediaRecensioni(0.0);
            }
        }
        return elenco;
    }

    @Transactional(readOnly = true)
    @Override
    public List<InfoClinicheDTO> prelevaDatiMappa(final Double lat, final Double lon) {
        if (lat < -90.f || lat > 90.f) {
            throw new IllegalArgumentException("La latitudine ricevuta non è compresa tra -90 e 90 gradi.");
        }

        if (lon < -180.f || lon > 180.f) {
            throw new IllegalArgumentException("La longitudine ricevuta non è compresa tra -180 e 180 gradi.");
        }

        final ZonedDateTime nowZdt = ZonedDateTime.now(clock).withZoneSameInstant(zoneId);
        final OrarioDiApertura.Giorno today = mapDayOfWeek(nowZdt.getDayOfWeek());
        final LocalTime now = nowZdt.toLocalTime();

        final List<Clinica> cliniche = clinicaRepository.findAll();
        final List<Clinica> top5 = cliniche.stream()
                .filter(c -> isClinicaAperta(c, today, now))
                .map(c -> new AbstractMap.SimpleEntry<>(
                        c, haversineKm(lat, lon, c.getLatitudine(), c.getLongitudine())
                ))
                .sorted(Comparator.comparingDouble(Map.Entry::getValue))
                .limit(5)
                .map(Map.Entry::getKey)
                .toList();

        if (top5.isEmpty()) {
            return List.of();
        }

        final List<Long> vetIds = top5.stream()
                .map(c -> c.getVeterinario().getId())
                .toList();

        final List<Object[]> reviewStatsRows = recensioneRepository.findReviewStatsByVeterinarioIds(vetIds);
        final Map<Long, ReviewStats> statsByVetId = new HashMap<>(vetIds.size());
        for (final Object[] row : reviewStatsRows) {
            final Long vetId = ((Number) row[0]).longValue();
            final int count = ((Number) row[1]).intValue();
            final double avg = ((Number) row[2]).doubleValue();
            statsByVetId.put(vetId, new ReviewStats(count, avg));
        }

        return top5.stream()
                .map(c -> toInfoClinicheDTO(c, statsByVetId.getOrDefault(c.getVeterinario().getId(), EMPTY_STATS)))
                .toList();
    }

    private InfoClinicheDTO toInfoClinicheDTO(final Clinica c, final ReviewStats stats) {
        return new InfoClinicheDTO(
                c.getId(),
                c.getNome(),
                c.getIndirizzo(),
                c.getNumeroTelefono(),
                c.getVeterinario().getId(),
                c.getVeterinario().getNome(),
                c.getVeterinario().getCognome(),
                stats.count(),
                stats.avg(),
                c.getLatitudine(),
                c.getLongitudine(),
                c.getOrariApertura().stream()
                        .map(o -> new OrariClinicaResponseDTO(
                                o.getGiorno(),
                                o.getOrarioApertura(),
                                o.getOrarioChiusura(),
                                o.getAperto24h()
                        ))
                        .toList()
        );
    }

    /**
     * Calcola la distanza in km tra due punti (lat, lon) usando la formula di Haversine.
     */
    public double haversineKm(final double lat1, final double lon1, final double lat2, final double lon2) {
        final double R = 6371.0; // raggio medio Terra in km
        final double dLat = Math.toRadians(lat2 - lat1);
        final double dLon = Math.toRadians(lon2 - lon1);
        final double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        final double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    /**
     * Stabilisce se una clinica è aperta in tempo reale.
     *
     * @param c La clinica oggetto della verifica
     */
    @Transactional(readOnly = true)
    protected boolean isClinicaAperta(final Clinica c) {
        final ZonedDateTime nowZdt = ZonedDateTime.now(clock).withZoneSameInstant(zoneId);
        final OrarioDiApertura.Giorno today = mapDayOfWeek(nowZdt.getDayOfWeek());
        final LocalTime now = nowZdt.toLocalTime();
        return isClinicaAperta(c, today, now);
    }

    private boolean isClinicaAperta(final Clinica c, final OrarioDiApertura.Giorno today, final LocalTime now) {
        final List<OrarioDiApertura> orari = c.getOrariApertura();
        if (orari == null || orari.isEmpty()) {
            return false;
        }

        for (final OrarioDiApertura o : orari) {
            if (o.getGiorno() != today) {
                continue;
            }

            if (Boolean.TRUE.equals(o.getAperto24h())) {
                return true;
            }

            final LocalTime apertura = o.getOrarioApertura();
            final LocalTime chiusura = o.getOrarioChiusura();

            if (chiusura.isAfter(apertura)) {
                if (!now.isBefore(apertura) && now.isBefore(chiusura)) {
                    return true;
                }
            } else {
                if (!now.isBefore(apertura) || now.isBefore(chiusura)) {
                    return true;
                }
            }
        }
        return false;
    }

    private OrarioDiApertura.Giorno mapDayOfWeek(final DayOfWeek dow) {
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
