package unqTravel.catalogo;

import java.time.*;
import java.util.*;
import java.util.stream.Stream;

/**
 * Calendario de cupos de un servicio: asocia cada fecha con su CupoDiario.
 * Una fecha sin entrada equivale a "sin cupo" (total 0, reservado 0).
 */
public class CupoSin2Maps {

	private final Map<LocalDate, CupoDiario> dias = new HashMap<>();

	// GETTERS
	public Integer getTotal(LocalDate fecha) {
		return this.diaOVacio(fecha).getTotal();
	}

	public Integer getReservado(LocalDate fecha) {
		return this.diaOVacio(fecha).getReservado();
	}

	public Integer getDisponibilidad(LocalDate fecha) {
		return this.diaOVacio(fecha).getDisponibilidad();
	}

	// DEFINIR CUPO TOTAL
	public void definirTotal(LocalDate fecha, Integer cantidad) {
		validarTotal(fecha, cantidad);
		this.diaParaEscribir(fecha).definirTotal(cantidad);
	}

	public void definirTotal(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
		List<LocalDate> fechas = dias(fecIni, fecFin).toList();
		// Primero valido todos los días y recién después modifico: o se aplica todo o nada.
		fechas.forEach(f -> validarTotal(f, cantidad));
		fechas.forEach(f -> this.diaParaEscribir(f).definirTotal(cantidad));
	}

	// DISPONIBILIDAD
	public boolean hayDisponibilidad(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
		validarCantidad(cantidad);
		return dias(fecIni, fecFin).allMatch(f -> hayDisponibilidadIndividual(f, cantidad));
	}

	public boolean hayDisponibilidadIndividual(LocalDate fecha, Integer cantidad) {
		return this.diaOVacio(fecha).hayDisponibilidad(cantidad);
	}

	// RESERVAR / RESTAURAR
	public void reservar(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
		if (!hayDisponibilidad(fecIni, fecFin, cantidad)) {
			throw new IllegalArgumentException("No hay cupo suficiente");
		}
		dias(fecIni, fecFin).forEach(f -> this.diaParaEscribir(f).reservar(cantidad));
	}

	public void restaurar(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
		validarCantidad(cantidad);
		List<LocalDate> fechas = dias(fecIni, fecFin).toList();
		if (fechas.stream().anyMatch(f -> !this.diaOVacio(f).puedeRestaurar(cantidad))) {
			throw new IllegalArgumentException("No se puede restaurar más de lo reservado");
		}
		fechas.forEach(f -> this.diaParaEscribir(f).restaurar(cantidad));
	}

	// ACCESO A LOS DIAS
	// Para leer: si no existe el día devuelvo uno vacío NUEVO que no se guarda,
	// así consultar una fecha no ensucia el map ni comparte estado mutable.
	private CupoDiario diaOVacio(LocalDate fecha) {
		return this.dias.getOrDefault(fecha, new CupoDiario());
	}

	// Para escribir: lo creo la primera vez y lo guardo.
	private CupoDiario diaParaEscribir(LocalDate fecha) {
		return this.dias.computeIfAbsent(fecha, f -> new CupoDiario());
	}

	// VALIDACIONES
	private void validarTotal(LocalDate fecha, Integer cantidad) {
		if (fecha == null || cantidad == null) {
			throw new IllegalArgumentException("La fecha y la cantidad son obligatorias");
		}
		this.diaOVacio(fecha).validarTotal(cantidad);
	}

	private void validarCantidad(Integer cantidad) {
		if (cantidad == null || cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a 0");
		}
	}

	private Stream<LocalDate> dias(LocalDate fecIni, LocalDate fecFin) {
		if (fecIni == null || fecFin == null) {
			throw new IllegalArgumentException("Las fechas son obligatorias");
		}
		if (fecFin.isBefore(fecIni)) {
			throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio");
		}
		return fecIni.datesUntil(fecFin.plusDays(1));
	}
}
