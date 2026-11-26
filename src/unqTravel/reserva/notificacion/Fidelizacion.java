package unqTravel.reserva.notificacion;

import java.util.Objects;

import unqTravel.reserva.Estado;
import unqTravel.reserva.Reserva;


/** ConcreteObserver: ante una cancelacion, envia un cupon del 5 %. */
public class Fidelizacion implements ObservadorReserva {

    private final MailSender mailSender;

    public Fidelizacion(MailSender mailSender) {
        this.mailSender = Objects.requireNonNull(mailSender, "El MailSender no puede ser nulo");
    }

    @Override
    public void reservaCancelada(Reserva reserva, Estado anterior) {
        enviarCupon(reserva);
    }

    private void enviarCupon(Reserva reserva) {
        mailSender.enviarMail(reserva.getCliente().getEmail(),
                "Tu cupon de descuento del 5%",
                "Lamentamos que hayas cancelado tu reserva. Te regalamos un cupon del 5% de descuento para tu proxima reserva.",
                null);
    }
}
