package com.example.guardian;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombreCompleto;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Rol rol;

    @Column(length = 20)
    private String placaVehiculo;

    @Column(length = 100)
    private String resetToken;

    private LocalDateTime tokenExpiracion;

    // --- Datos de emergencia (Motociclista) ---
    @Column(length = 25)
    private String numeroCc;

    @Column(length = 10)
    private String grupoSanguineo;

    @Column(length = 100)
    private String nombreFamiliar;

    @Column(length = 25)
    private String numeroEmergencia;

    @Column(length = 100)
    private String eps;

    @Column(length = 80)
    private String soat;

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public String getPlacaVehiculo() { return placaVehiculo; }
    public void setPlacaVehiculo(String placaVehiculo) { this.placaVehiculo = placaVehiculo; }

    public String getResetToken() { return resetToken; }
    public void setResetToken(String resetToken) { this.resetToken = resetToken; }

    public LocalDateTime getTokenExpiracion() { return tokenExpiracion; }
    public void setTokenExpiracion(LocalDateTime tokenExpiracion) { this.tokenExpiracion = tokenExpiracion; }

    public String getNumeroCc() { return numeroCc; }
    public void setNumeroCc(String numeroCc) { this.numeroCc = numeroCc; }

    public String getGrupoSanguineo() { return grupoSanguineo; }
    public void setGrupoSanguineo(String grupoSanguineo) { this.grupoSanguineo = grupoSanguineo; }

    public String getNombreFamiliar() { return nombreFamiliar; }
    public void setNombreFamiliar(String nombreFamiliar) { this.nombreFamiliar = nombreFamiliar; }

    public String getNumeroEmergencia() { return numeroEmergencia; }
    public void setNumeroEmergencia(String numeroEmergencia) { this.numeroEmergencia = numeroEmergencia; }

    public String getEps() { return eps; }
    public void setEps(String eps) { this.eps = eps; }

    public String getSoat() { return soat; }
    public void setSoat(String soat) { this.soat = soat; }
}
