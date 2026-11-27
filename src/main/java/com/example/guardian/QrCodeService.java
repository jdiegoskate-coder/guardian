package com.example.guardian;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.EnumMap;
import java.util.Map;

@Service
public class QrCodeService {

    public String generarQrBase64(Usuario usuario) {
        String nombreCompleto = usuario != null ? usuario.getNombreCompleto() : null;
        String grupoSanguineo = usuario != null ? usuario.getGrupoSanguineo() : null;
        String nombreFamiliar = usuario != null ? usuario.getNombreFamiliar() : null;
        String numeroEmergencia = usuario != null ? usuario.getNumeroEmergencia() : null;
        String eps = usuario != null ? usuario.getEps() : null;

        String contenido = "GUARDIÁN - DATOS DE EMERGENCIA\n"
                + "Nombre completo: " + valorSeguro(nombreCompleto) + "\n"
                + "Tipo sanguíneo: " + valorSeguro(grupoSanguineo) + "\n"
                + "Contacto de emergencia: " + valorSeguro(nombreFamiliar) + "\n"
                + "Número de emergencia: " + valorSeguro(numeroEmergencia) + "\n"
                + "EPS: " + valorSeguro(eps);

        try {
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, StandardCharsets.UTF_8.name());

            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(contenido, BarcodeFormat.QR_CODE, 260, 260, hints);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", outputStream);

            return Base64.getEncoder().encodeToString(outputStream.toByteArray());
        } catch (Exception e) {
            throw new IllegalStateException("No se pudo generar el código QR personal.", e);
        }
    }

    private String valorSeguro(String valor) {
        return (valor == null || valor.trim().isEmpty()) ? "No registrado" : valor.trim();
    }
}