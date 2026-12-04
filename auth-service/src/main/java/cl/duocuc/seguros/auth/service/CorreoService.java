package cl.duocuc.seguros.auth.service;

import cl.duocuc.seguros.auth.exception.ApiException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final ObjectProvider<JavaMailSender> mailSenderProvider;
    private final String remitente;
    private final String mailUsername;

    public CorreoService(ObjectProvider<JavaMailSender> mailSenderProvider,
                         @Value("${app.mail.from:}") String remitente,
                         @Value("${spring.mail.username:}") String mailUsername) {
        this.mailSenderProvider = mailSenderProvider;
        this.remitente = remitente;
        this.mailUsername = mailUsername;
    }

    public void enviarCredencialesUsuarioInterno(
            String correoDestino,
            String nombreCompleto,
            String rol,
            String correoCorporativo,
            String claveTemporal
    ) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        String from = (remitente != null && !remitente.isBlank()) ? remitente.trim() : mailUsername.trim();

        if (mailSender == null || from.isBlank()) {
            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "El servidor de correo SMTP no está configurado (define MAIL_USERNAME y MAIL_PASSWORD en Docker)"
            );
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(
                    message,
                    MimeMessageHelper.MULTIPART_MODE_MIXED_RELATED,
                    StandardCharsets.UTF_8.name()
            );

            helper.setFrom(from);
            helper.setTo(correoDestino);
            helper.setSubject("Tus credenciales de acceso - Seguros BPO (" + rol + ")");

            String textoPlano = String.format(
                    "Hola %s,%n%n" +
                    "Se ha creado tu cuenta interna en Seguros BPO con el rol de %s.%n%n" +
                    "Correo corporativo: %s%n" +
                    "Contraseña temporal: %s%n%n" +
                    "Por seguridad, al iniciar sesión por primera vez en la aplicación se te solicitará cambiar tu contraseña temporal por una definitiva.%n%n" +
                    "Saludos,%nEquipo Administración Seguros BPO",
                    nombreCompleto, rol, correoCorporativo, claveTemporal
            );

            String html = """
                    <div style="font-family: Arial, sans-serif; max-width: 560px; margin: 0 auto; padding: 24px; border: 1px solid #e2e8f0; border-radius: 12px; background-color: #ffffff;">
                      <h2 style="color: #1d4ed8; margin-top: 0;">Bienvenido/a a Seguros BPO</h2>
                      <p style="color: #334155; font-size: 15px;">Hola <strong>%s</strong>,</p>
                      <p style="color: #334155; font-size: 15px;">
                        Se ha habilitado tu cuenta interna con el perfil de <strong>%s</strong>. Utiliza las siguientes credenciales para ingresar a la aplicación:
                      </p>
                      <div style="background-color: #f8fafc; border: 1px solid #cbd5e1; border-radius: 8px; padding: 16px; margin: 18px 0;">
                        <p style="margin: 0 0 8px 0; color: #0f172a; font-size: 14px;">
                          <strong>Correo corporativo:</strong> %s
                        </p>
                        <p style="margin: 0; color: #0f172a; font-size: 15px;">
                          <strong>Contraseña temporal:</strong> <code style="background: #e2e8f0; padding: 3px 8px; border-radius: 4px; font-size: 15px;">%s</code>
                        </p>
                      </div>
                      <p style="color: #475569; font-size: 13px;">
                        Por seguridad, al iniciar sesión por primera vez el sistema te dirigirá automáticamente a la pantalla de cambio de contraseña.
                      </p>
                      <hr style="border: none; border-top: 1px solid #e2e8f0; margin: 20px 0;" />
                      <p style="color: #94a3b8; font-size: 12px; margin: 0;">Seguros BPO · Mensaje generado automáticamente</p>
                    </div>
                    """.formatted(
                    escaparHtml(nombreCompleto),
                    escaparHtml(rol),
                    escaparHtml(correoCorporativo),
                    escaparHtml(claveTemporal)
            );

            helper.setText(textoPlano, html);
            mailSender.send(message);
            log.info("Credenciales enviadas correctamente a {} para el usuario {}", correoDestino, correoCorporativo);
        } catch (MessagingException | MailException e) {
            log.error("Error enviando correo a {}: {}", correoDestino, e.getMessage(), e);
            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo enviar el correo a " + correoDestino + ": " + e.getMessage()
            );
        }
    }

    private static String escaparHtml(String valor) {
        if (valor == null) return "";
        return valor.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
