package unqTravel.reserva;

import unqTravel.reserva.notificacion.ObservadorReserva;

public class Cancelada extends Estado {

    @Override
    public String nombre() {
        return "CANCELADA";
    }

    @Override
    public boolean esVenta() {
        return false;
    }

    @Override
    public void notificarA(ObservadorReserva observador, Reserva reserva, Estado anterior) {
        observador.reservaCancelada(reserva, anterior);
    }

}
