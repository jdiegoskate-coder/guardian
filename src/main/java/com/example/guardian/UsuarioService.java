package com.example.guardian;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class UsuarioService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UsuarioService(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          EmailService emailService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    public void registrarUsuario(String nombreCompleto, String email, String password, Rol rol, String placa) {
        if (usuarioRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Ya existe una cuenta registrada con ese correo.");
        }
        if (rol != Rol.MOTOCICLISTA && rol != Rol.CONDUCTOR_AMBULANCIA) {
            throw new IllegalArgumentException("Rol no permitido.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);
        usuario.setPlacaVehiculo(placa);
        usuarioRepository.save(usuario);
    }

    public void actualizarDatosEmergencia(String email,
                                          String nombreCompleto,
                                          String numeroCc,
                                          String grupoSanguineo,
                                          String nombreFamiliar,
                                          String numeroEmergencia,
                                          String eps,
                                          String soat) {
        Usuario usuario = buscarPorEmail(email);
        usuario.setNombreCompleto(nombreCompleto != null ? nombreCompleto.trim() : null);
        usuario.setNumeroCc(numeroCc != null ? numeroCc.trim() : null);
        usuario.setGrupoSanguineo(grupoSanguineo != null ? grupoSanguineo.trim() : null);
        usuario.setNombreFamiliar(nombreFamiliar != null ? nombreFamiliar.trim() : null);
        usuario.setNumeroEmergencia(numeroEmergencia != null ? numeroEmergencia.trim() : null);
        usuario.setEps(eps != null ? eps.trim() : null);
        usuario.setSoat(soat != null ? soat.trim() : null);
        usuarioRepository.save(usuario);
    }

    public void iniciarRecuperacionPassword(String email, String baseUrl) {
        Optional<Usuario> opt = usuarioRepository.findByEmail(email);
        if (opt.isPresent()) {
            Usuario usuario = opt.get();
            String token = UUID.randomUUID().toString();
            usuario.setResetToken(token);
            usuario.setTokenExpiracion(LocalDateTime.now().plusMinutes(30));
            usuarioRepository.save(usuario);

            String enlace = baseUrl + "/restablecer-password?token=" + token;
            emailService.enviarCorreoRecuperacion(usuario.getEmail(), enlace);
        }
    }

    public boolean validarToken(String token) {
        return usuarioRepository.findByResetToken(token)
                .filter(u -> u.getTokenExpiracion() != null && u.getTokenExpiracion().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    public boolean actualizarPasswordConToken(String token, String nuevaPassword) {
        Optional<Usuario> opt = usuarioRepository.findByResetToken(token)
                .filter(u -> u.getTokenExpiracion() != null && u.getTokenExpiracion().isAfter(LocalDateTime.now()));

        if (opt.isEmpty()) return false;

        Usuario usuario = opt.get();
        usuario.setPassword(passwordEncoder.encode(nuevaPassword));
        usuario.setResetToken(null);
        usuario.setTokenExpiracion(null);
        usuarioRepository.save(usuario);
        return true;
    }

    public Usuario buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(email).orElseThrow();
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado"));

        return new User(
                usuario.getEmail(),
                usuario.getPassword(),
                List.of(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()))
        );
    }
}