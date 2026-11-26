package unqTravel.reserva.notificacion;

import java.util.Objects;

import unqTravel.reserva.Estado;
import unqTravel.reserva.Reserva;

/** ConcreteObserver: avisa por mail al cliente solo en CONFIRMADA, EN_CURSO y FINALIZADA. */
public class NotificadorEmail implements ObservadorReserva {

    private final MailSender mailSender;

    public NotificadorEmail(MailSender mailSender) {
        this.mailSender = Objects.requireNonNull(mailSender, "El MailSender no puede ser nulo");
    }

    @Override
    public void reservaConfirmada(Reserva reserva, Estado anterior) {
        notificarMail(reserva);
    }

    @Override
    public void reservaEnCurso(Reserva reserva, Estado anterior) {
        notificarMail(reserva);
    }

    @Override
    public void reservaFinalizada(Reserva reserva, Estado anterior) {
        notificarMail(reserva);
    }

    private void notificarMail(Reserva reserva) {
        mailSender.enviarMail(reserva.getCliente().getEmail(),
                "Estado de tu reserva",
                "Tu reserva paso a estado " + reserva.getEstado().nombre(),
                null);
    }
}
