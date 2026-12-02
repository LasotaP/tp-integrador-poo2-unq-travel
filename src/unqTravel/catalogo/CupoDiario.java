package unqTravel.catalogo;

/**
 * Cupo de un único día: guarda cuántas unidades hay en total y cuántas están reservadas.
 * Es la dueña de la invariante "0 <= reservado <= total".
 * Es package-private: solo la usa Cupo, el resto del sistema no la conoce.
 */
class CupoDiario {

	private int total;
	private int reservado;

	// GETTERS
	int getTotal() {
		return total;
	}

	int getReservado() {
		return reservado;
	}

	int getDisponibilidad() {
		return total - reservado;
	}

	boolean hayDisponibilidad(int cantidad) {
		return getDisponibilidad() >= cantidad;
	}

	boolean puedeRestaurar(int cantidad) {
		return reservado >= cantidad;
	}

	// OPERACIONES
	void definirTotal(int cantidad) {
		validarTotal(cantidad);
		this.total = cantidad;
	}

	void reservar(int cantidad) {
		if (!hayDisponibilidad(cantidad)) {
			throw new IllegalArgumentException("No hay cupo suficiente");
		}
		this.reservado += cantidad;
	}

	void restaurar(int cantidad) {
		if (!puedeRestaurar(cantidad)) {
			throw new IllegalArgumentException("No se puede restaurar más de lo reservado");
		}
		this.reservado -= cantidad;
	}

	// Se expone para poder validar un rango completo antes de modificar cualquier día.
	void validarTotal(int cantidad) {
		if (cantidad < 0) {
			throw new IllegalArgumentException("El cupo total no puede ser negativo");
		}
		if (cantidad < reservado) {
			throw new IllegalArgumentException("No se puede bajar el cupo total por debajo de lo ya reservado");
		}
	}
}
