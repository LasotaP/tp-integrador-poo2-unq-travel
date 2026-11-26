package unqTravel.reserva;

import unqTravel.reserva.notificacion.ObservadorReserva;

/** Estado terminal: no permite ninguna operacion. */
public class Finalizada extends Estado {

    @Override
    public String nombre() {
        return "FINALIZADA";
    }

    @Override
    public void notificarA(ObservadorReserva observador, Reserva reserva, Estado anterior) {
        observador.reservaFinalizada(reserva, anterior);
    }

}
