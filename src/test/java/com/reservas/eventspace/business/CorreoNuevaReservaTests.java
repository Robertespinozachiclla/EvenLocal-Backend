package com.reservas.eventspace.business;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.mail.MailSendException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

class CorreoNuevaReservaTests {
    private final JavaMailSender smtp = mock(JavaMailSender.class);

    @Test
    void preparaElAvisoParaElPropietarioConUnEnlaceAlPanel() {
        servicio().avisar(solicitud());

        var mensaje = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(smtp).send(mensaje.capture());
        assertThat(mensaje.getValue().getTo()).containsExactly("propietario@example.test");
        assertThat(mensaje.getValue().getText()).contains("Salón de pruebas", "reserva-123", "https://evenloc.example.test/panel/reservas");
    }

    @Test
    void capturaUnFalloDelServidorDeCorreo() {
        doThrow(new MailSendException("SMTP de prueba no disponible")).when(smtp).send(any(SimpleMailMessage.class));
        servicio().avisar(solicitud());
        verify(smtp).send(any(SimpleMailMessage.class));
    }

    private CorreoNuevaReserva servicio() {
        var beans = new StaticListableBeanFactory();
        beans.addBean("smtp", smtp);
        return new CorreoNuevaReserva(beans.getBeanProvider(JavaMailSender.class), "evenloc@example.test", "https://evenloc.example.test/");
    }

    private CorreoNuevaReserva.Solicitud solicitud() {
        LocalDateTime inicio = LocalDateTime.of(2035, 3, 2, 10, 0);
        return new CorreoNuevaReserva.Solicitud("propietario@example.test", "Salón de pruebas", inicio, inicio.plusHours(2), 30, "reserva-123");
    }
}
