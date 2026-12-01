package unqTravel.reserva.notificacion;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import unqTravel.SetUpTest;
import unqTravel.reserva.Confirmada;
import unqTravel.reserva.SolicitudPendiente;

/**
 * Usa notificadorEmail, mailSender (mock), cliente y reservaRecepcion del SetUpTest.
 *
 * El mensaje del mail toma el estado de reserva.getEstado(), asi que para verificar su contenido
 * la reserva tiene que cambiar de estado de verdad: se la lleva por el ciclo de vida con el
 * notificador registrado como observador, igual que en produccion.
 */
class NotificadorEmailTest extends SetUpTest {

    @BeforeEach
    void registrarNotificador() {
        reservaRecepcion.agregarObservador(notificadorEmail);
    }

    private void assertMailEnviadoConEstado(String estado) {
        ArgumentCaptor<String> mensaje = ArgumentCaptor.forClass(String.class);
        verify(mailSender).enviarMail(eq(cliente.getEmail()), anyString(), mensaje.capture(), isNull());
        assertTrue(mensaje.getValue().contains(estado),
                "El mensaje deberia mencionar " + estado + " pero fue: " + mensaje.getValue());
    }

    @Test
    void noSePuedeCrearSinMailSender() {
        assertThrows(NullPointerException.class, () -> new NotificadorEmail(null));
    }

    // ---------- estados que SI notifican ----------

    @Test
    void notificaAlClienteCuandoLaReservaPasaAConfirmada() {
        reservaRecepcion.confirmar();

        assertMailEnviadoConEstado("CONFIRMADA");
    }

    @Test
    void notificaAlClienteCuandoLaReservaPasaAEnCurso() {
        reservaRecepcion.confirmar();
        reservaRecepcion.hacerCheckIn();
        clearInvocations(mailSender); // descarto el mail de CONFIRMADA

        reservaRecepcion.iniciarViaje();

        assertMailEnviadoConEstado("EN_CURSO");
    }

    @Test
    void notificaAlClienteCuandoLaReservaPasaAFinalizada() {
        reservaRecepcion.confirmar();
        reservaRecepcion.hacerCheckIn();
        reservaRecepcion.iniciarViaje();
        clearInvocations(mailSender); // descarto los mails anteriores

        reservaRecepcion.finalizarViaje();

        assertMailEnviadoConEstado("FINALIZADA");
    }

    @Test
    void enviaUnSoloMailPorCambioDeEstado() {
        reservaRecepcion.confirmar();

        verify(mailSender, times(1)).enviarMail(anyString(), anyString(), anyString(), any());
    }

    // ---------- estados que NO notifican ----------

    @Test
    void noNotificaCuandoPasaAEnCheckIn() {
        reservaRecepcion.confirmar();
        clearInvocations(mailSender); // descarto el mail de CONFIRMADA

        reservaRecepcion.hacerCheckIn();

        verifyNoInteractions(mailSender);
    }

    @Test
    void noNotificaCuandoPasaACancelada() {
        reservaRecepcion.confirmar();
        clearInvocations(mailSender); // descarto el mail de CONFIRMADA

        reservaRecepcion.cancelar();

        verifyNoInteractions(mailSender);
    }

    @Test
    void noNotificaCuandoSeCancelaUnaReservaPendiente() {
        reservaRecepcion.cancelar();

        verifyNoInteractions(mailSender);
    }


}
