package com.example.guardian;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AlertaService {

    private static final List<String> ESTADOS_ABIERTOS = List.of("ACTIVA", "EN_CAMINO");

    private final AlertaRepository alertaRepository;

    public AlertaService(AlertaRepository alertaRepository) {
        this.alertaRepository = alertaRepository;
    }

    @Transactional
    public Alerta crearOActualizarAlerta(Usuario motociclista, Double latitud, Double longitud, Float precisionMetros) {
        if (motociclista == null) {
            throw new IllegalArgumentException("El motociclista es obligatorio para generar la alerta.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        Alerta alerta = alertaRepository
                .findFirstByMotociclistaAndEstadoInOrderByFechaHoraDesc(motociclista, ESTADOS_ABIERTOS)
                .orElseGet(() -> {
                    Alerta nueva = new Alerta();
                    nueva.setMotociclista(motociclista);
                    nueva.setEstado("ACTIVA");
                    nueva.setFechaHora(ahora);
                    return nueva;
                });

        alerta.setLatitud(latitud);
        alerta.setLongitud(longitud);
        alerta.setPrecisionMetros(precisionMetros);
        alerta.setFechaUbicacion(ahora);

        return alertaRepository.save(alerta);
    }

    @Transactional
    public Alerta emitirAlerta(Usuario motociclista) {
        return crearOActualizarAlerta(motociclista, null, null, null);
    }

    @Transactional
    public Alerta emitirAlerta(Usuario motociclista, Double latitud, Double longitud, Float precisionMetros) {
        return crearOActualizarAlerta(motociclista, latitud, longitud, precisionMetros);
    }

    @Transactional(readOnly = true)
    public Alerta buscarAlertaActivaDeMotociclista(Usuario motociclista) {
        if (motociclista == null) {
            return null;
        }
        return alertaRepository
                .findFirstByMotociclistaAndEstadoInOrderByFechaHoraDesc(motociclista, ESTADOS_ABIERTOS)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public Optional<Alerta> buscarAlertaActivaOptional(Usuario motociclista) {
        if (motociclista == null) {
            return Optional.empty();
        }
        return alertaRepository.findFirstByMotociclistaAndEstadoInOrderByFechaHoraDesc(motociclista, ESTADOS_ABIERTOS);
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarAlertasAbiertas() {
        return alertaRepository.findByEstadoInOrderByFechaHoraDesc(ESTADOS_ABIERTOS);
    }

    @Transactional(readOnly = true)
    public List<Alerta> listarAlertasPendientes() {
        return listarAlertasAbiertas();
    }

    @Transactional
    public Alerta marcarEnCamino(Long alertaId, Usuario ambulancia) {
        Alerta alerta = alertaRepository.findById(alertaId)
                .orElseThrow(() -> new IllegalArgumentException("Alerta no encontrada: " + alertaId));
        alerta.setConductorAmbulancia(ambulancia);
        alerta.setEstado("EN_CAMINO");
        return alertaRepository.save(alerta);
    }

    @Transactional
    public Alerta aceptarAlerta(Long alertaId, Usuario ambulancia) {
        return marcarEnCamino(alertaId, ambulancia);
    }

    @Transactional
    public Alerta finalizarAlerta(Long alertaId) {
        Alerta alerta = alertaRepository.findById(alertaId)
                .orElseThrow(() -> new IllegalArgumentException("Alerta no encontrada: " + alertaId));
        alerta.setEstado("FINALIZADA");
        return alertaRepository.save(alerta);
    }
}