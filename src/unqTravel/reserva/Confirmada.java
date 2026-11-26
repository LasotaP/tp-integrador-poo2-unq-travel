package unqTravel.reserva;

import unqTravel.reserva.notificacion.ObservadorReserva;

public class Confirmada extends Estado {

	
	@Override
	public void hacerCheckIn(Reserva reserva) {
		reserva.cambiarEstado(new EnCheckIn());
	}
	
	@Override
	public void cancelar(Reserva reserva) {
		reserva.restaurarServicios();
		reserva.cambiarEstado(new Cancelada());
	}

    @Override
    public String nombre() {
        return "CONFIRMADA";
    }

    @Override
    public void notificarA(ObservadorReserva observador, Reserva reserva, Estado anterior) {
        observador.reservaConfirmada(reserva, anterior);
    }

}
