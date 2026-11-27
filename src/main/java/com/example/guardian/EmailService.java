package com.example.guardian;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreoRecuperacion(String destino, String enlace) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setTo(destino);
        mensaje.setSubject("Guardián - Restablecer contraseña");
        mensaje.setText("Hola,\n\nRecibimos una solicitud para restablecer tu contraseña en Guardián.\n"
                + "Haz clic en el siguiente enlace (válido por 30 minutos):\n"
                + enlace + "\n\nSi no solicitaste este cambio, ignora este mensaje.");
        mailSender.send(mensaje);
    }
}