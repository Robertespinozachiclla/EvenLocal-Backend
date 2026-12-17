package com.reservas.eventspace.business;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class CorreoNuevaReserva {
    private static final Logger LOG = LoggerFactory.getLogger(CorreoNuevaReserva.class);
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final ObjectProvider<JavaMailSender> correo;
    private final String remitente;
    private final String panel;

    public CorreoNuevaReserva(ObjectProvider<JavaMailSender> correo,
            @Value("${app.mail.from:}") String remitente,
            @Value("${app.frontend-url:http://localhost:4200}") String frontend) {
        this.correo = correo;
        this.remitente = remitente;
        this.panel = frontend.replaceAll("/+$", "") + "/panel/reservas";
    }

    @TransactionalEventListener
    @Async
    public void avisar(Solicitud solicitud) {
        JavaMailSender remitidor = correo.getIfAvailable();
        if (remitidor == null || remitente.isBlank()) return;

        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(solicitud.destinatario());
        mensaje.setSubject("Nueva solicitud de reserva en EvenLoc");
        mensaje.setText("""
                Recibiste una solicitud de reserva para %s.

                Horario de Lima: %s a %s
                Invitados: %d
                Código: %s

                Consulta la reserva y su estado en %s
                """.formatted(solicitud.local(), solicitud.inicio().format(FECHA), solicitud.fin().format(FECHA),
                solicitud.invitados(), solicitud.idReserva(), panel));
        try {
            remitidor.send(mensaje);
        } catch (MailException exception) {
            LOG.warn("No se pudo enviar el aviso de la reserva {}", solicitud.idReserva());
        }
    }

    record Solicitud(String destinatario, String local, LocalDateTime inicio, LocalDateTime fin,
            int invitados, String idReserva) {}
}
