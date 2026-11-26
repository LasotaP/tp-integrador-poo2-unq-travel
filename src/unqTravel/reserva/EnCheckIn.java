package unqTravel.reserva;

import unqTravel.reserva.notificacion.ObservadorReserva;

import java.time.LocalDate;

import unqTravel.comprobante.Voucher;

public class EnCheckIn extends Estado {


    @Override
    public void iniciarViaje(Reserva reserva) {
        reserva.cambiarEstado(new EnCurso());
    }

    @Override
    public void cancelar(Reserva reserva) {
    	reserva.restaurarServicios();
    	reserva.addComprobante(new Voucher(reserva.getNumeroReserva(), LocalDate.now(),reserva.getCliente(),reserva.getItemsReserva(), reserva.getCostoTotal()));
    	
        reserva.cambiarEstado(new Cancelada());
    }

    @Override
    public String nombre() {
        return "EN_CHECKIN";
    }

    @Override
    public void notificarA(ObservadorReserva observador, Reserva reserva, Estado anterior) {
        observador.reservaEnCheckIn(reserva, anterior);
    }

}
