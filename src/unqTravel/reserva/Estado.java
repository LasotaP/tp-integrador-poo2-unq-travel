package unqTravel.reserva;

import unqTravel.reserva.notificacion.ObservadorReserva;

public abstract class Estado {
	
	/*
	 Rol State. Por defecto toda operacion es invalida y lanza una
	 OperacionInvalidaException, cada estado sobrescribe solo las permitidas.
	 */	
	
    public void agregarItemReserva(Reserva reserva, ItemReserva itemReserva) {
        throw operacionInvalida("agregar servicios");
    }

    public void quitarItemReserva(Reserva reserva, ItemReserva itemReserva) {
        throw operacionInvalida("quitar servicios");
    }

    public void confirmar(Reserva reserva) {
        throw operacionInvalida("confirmar");
    }

    public void hacerCheckIn(Reserva reserva) {
        throw operacionInvalida("hacer el check-in");
    }

    public void iniciarViaje(Reserva reserva) {
        throw operacionInvalida("iniciar el viaje");
    }

    public void finalizarViaje(Reserva reserva) {
        throw operacionInvalida("finalizar el viaje");
    }

    public void cancelar(Reserva reserva) {
        throw operacionInvalida("cancelar");
    }

    /** Nombre legible del estado (para mensajes). */
    public abstract String nombre();

    /** Una reserva cuenta como venta salvo que este pendiente o cancelada. */
    public boolean esVenta() {
        return true;
    }

    /**
     * Double dispatch: este estado, que acaba de ser el nuevo estado de la reserva,
     * avisa al observador el hook que le corresponde. Por defecto no avisa nada.
     */
    public void notificarA(ObservadorReserva observador, Reserva reserva, Estado anterior) {
    }

    private OperacionInvalidaException operacionInvalida(String operacion) {
        return new OperacionInvalidaException(operacion, nombre());
    }

}
