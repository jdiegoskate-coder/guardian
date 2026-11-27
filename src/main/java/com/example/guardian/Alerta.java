package com.example.guardian;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "alertas")
public class Alerta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "motociclista_id")
    private Usuario motociclista;

    @ManyToOne
    @JoinColumn(name = "ambulancia_id")
    private Usuario conductorAmbulancia;

    @Column(nullable = false, length = 20)
    private String estado;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Column
    private Double latitud;

    @Column
    private Double longitud;

    @Column
    private Float precisionMetros;

    @Column
    private LocalDateTime fechaUbicacion;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getMotociclista() {
        return motociclista;
    }

    public void setMotociclista(Usuario motociclista) {
        this.motociclista = motociclista;
    }

    public Usuario getConductorAmbulancia() {
        return conductorAmbulancia;
    }

    public void setConductorAmbulancia(Usuario conductorAmbulancia) {
        this.conductorAmbulancia = conductorAmbulancia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }

    public Float getPrecisionMetros() {
        return precisionMetros;
    }

    public void setPrecisionMetros(Float precisionMetros) {
        this.precisionMetros = precisionMetros;
    }

    public LocalDateTime getFechaUbicacion() {
        return fechaUbicacion;
    }

    public void setFechaUbicacion(LocalDateTime fechaUbicacion) {
        this.fechaUbicacion = fechaUbicacion;
    }

    @Transient
    public String getGoogleMapsUrl() {
        if (latitud == null || longitud == null) {
            return null;
        }
        return String.format(java.util.Locale.US, "https://www.google.com/maps?q=%.6f,%.6f", latitud, longitud);
    }
}
