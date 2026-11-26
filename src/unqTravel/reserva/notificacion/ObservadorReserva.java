package unqTravel.reserva.notificacion;

import unqTravel.reserva.Estado;
import unqTravel.reserva.Reserva;

/*
 Rol Observer. Cada hook corresponde a un cambio de estado de la reserva y recibe el estado anterior
 (el nuevo es reserva.getEstado()). Los hooks son vacios por defecto: cada subsistema
 sobrescribe solo los cambios que le interesan.
 */
public interface ObservadorReserva {

    default void reservaConfirmada(Reserva reserva, Estado anterior) {}

    default void reservaEnCheckIn(Reserva reserva, Estado anterior) {}

    default void reservaEnCurso(Reserva reserva, Estado anterior) {}

    default void reservaFinalizada(Reserva reserva, Estado anterior) {}

    default void reservaCancelada(Reserva reserva, Estado anterior) {}
}
