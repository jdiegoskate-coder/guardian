package com.example.guardian;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UsuarioService usuarioService;
    private final AlertaService alertaService;
    private final QrCodeService qrCodeService;

    public AuthController(UsuarioService usuarioService,
                          AlertaService alertaService,
                          QrCodeService qrCodeService) {
        this.usuarioService = usuarioService;
        this.alertaService = alertaService;
        this.qrCodeService = qrCodeService;
    }

    @GetMapping("/")
    public String inicio() {
        return "index";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("roles", Rol.values());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(@RequestParam String nombreCompleto,
                                   @RequestParam String email,
                                   @RequestParam String password,
                                   @RequestParam Rol rol,
                                   @RequestParam(required = false) String placaVehiculo,
                                   RedirectAttributes redirect) {
        try {
            usuarioService.registrarUsuario(nombreCompleto, email, password, rol, placaVehiculo);
            redirect.addFlashAttribute("exito", "Cuenta creada correctamente. Ya puedes iniciar sesión.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/registro";
        }
    }

    @GetMapping("/olvidar-password")
    public String mostrarOlvidarPassword() {
        return "olvidar-password";
    }

    @PostMapping("/olvidar-password")
    public String procesarOlvidarPassword(@RequestParam String email,
                                          HttpServletRequest request,
                                          RedirectAttributes redirect) {
        String baseUrl = request.getRequestURL().toString().replace(request.getRequestURI(), "");
        usuarioService.iniciarRecuperacionPassword(email, baseUrl);
        redirect.addFlashAttribute("mensaje", "Si el correo está registrado, recibirás un enlace para restablecer tu contraseña.");
        return "redirect:/olvidar-password";
    }

    @GetMapping("/restablecer-password")
    public String mostrarRestablecer(@RequestParam String token, Model model) {
        if (!usuarioService.validarToken(token)) {
            model.addAttribute("tokenInvalido", true);
        }
        model.addAttribute("token", token);
        return "restablecer-password";
    }

    @PostMapping("/restablecer-password")
    public String procesarRestablecer(@RequestParam String token,
                                      @RequestParam String password,
                                      RedirectAttributes redirect) {
        boolean actualizado = usuarioService.actualizarPasswordConToken(token, password);
        if (actualizado) {
            redirect.addFlashAttribute("exito", "Contraseña actualizada. Inicia sesión con tu nueva clave.");
            return "redirect:/login";
        }
        redirect.addFlashAttribute("error", "El enlace es inválido o ha expirado.");
        return "redirect:/olvidar-password";
    }

    @GetMapping("/panel")
    public String panel(Authentication auth, Model model) {
        Usuario usuario = usuarioService.buscarPorEmail(auth.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("qrBase64", qrCodeService.generarQrBase64(usuario));

        if (usuario.getRol() == Rol.MOTOCICLISTA) {
            model.addAttribute("alertaActiva", alertaService.buscarAlertaActivaDeMotociclista(usuario));
        } else if (usuario.getRol() == Rol.CONDUCTOR_AMBULANCIA) {
            model.addAttribute("alertas", alertaService.listarAlertasPendientes());
        }
        return "panel";
    }

    @PostMapping("/panel/datos-emergencia")
    public String guardarDatosEmergencia(Authentication auth,
                                         @RequestParam String nombreCompleto,
                                         @RequestParam String numeroCc,
                                         @RequestParam String grupoSanguineo,
                                         @RequestParam String nombreFamiliar,
                                         @RequestParam String numeroEmergencia,
                                         @RequestParam String eps,
                                         @RequestParam String soat,
                                         RedirectAttributes redirect) {
        usuarioService.actualizarDatosEmergencia(
                auth.getName(), nombreCompleto, numeroCc, grupoSanguineo, nombreFamiliar, numeroEmergencia, eps, soat);
        redirect.addFlashAttribute("exitoPanel", "Datos de emergencia guardados correctamente.");
        return "redirect:/panel";
    }

    @PostMapping("/panel/emitir-alerta")
    public String emitirAlerta(Authentication auth, RedirectAttributes redirect) {
        try {
            Usuario motociclista = usuarioService.buscarPorEmail(auth.getName());
            alertaService.emitirAlerta(motociclista);
            redirect.addFlashAttribute("exitoPanel", "¡Alerta SOS emitida! Los conductores de ambulancia ya pueden ver tu ficha de emergencia.");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("errorPanel", e.getMessage());
        }
        return "redirect:/panel";
    }

    @PostMapping("/panel/aceptar-alerta/{id}")
    public String aceptarAlerta(@PathVariable Long id, Authentication auth, RedirectAttributes redirect) {
        Usuario conductor = usuarioService.buscarPorEmail(auth.getName());
        alertaService.aceptarAlerta(id, conductor);
        redirect.addFlashAttribute("exitoPanel", "Has aceptado la alerta. Unidad en camino.");
        return "redirect:/panel";
    }

    @PostMapping("/panel/finalizar-alerta/{id}")
    public String finalizarAlerta(@PathVariable Long id, RedirectAttributes redirect) {
        alertaService.finalizarAlerta(id);
        redirect.addFlashAttribute("exitoPanel", "Alerta marcada como atendida/finalizada.");
        return "redirect:/panel";
    }
}