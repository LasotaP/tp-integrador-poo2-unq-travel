package unqTravel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// Está en el mismo paquete que CupoDiario porque la clase es package-private.
class CupoDiarioTest {

	private CupoDiario dia;

	@BeforeEach
	void setUp() {
		dia = new CupoDiario();
	}

	// ESTADO INICIAL
	@Test
	void unDiaNuevoNoTieneCupoNiReservas() {
		assertEquals(0, dia.getTotal());
		assertEquals(0, dia.getReservado());
		assertEquals(0, dia.getDisponibilidad());
	}

	// DEFINIR TOTAL
	@Test
	void definirTotalActualizaTotalYDisponibilidad() {
		dia.definirTotal(10);

		assertEquals(10, dia.getTotal());
		assertEquals(0, dia.getReservado());
		assertEquals(10, dia.getDisponibilidad());
	}

	@Test
	void definirTotalPuedeSerCero() {
		dia.definirTotal(0);

		assertEquals(0, dia.getTotal());
	}

	@Test
	void definirTotalNegativoLanzaExcepcion() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dia.definirTotal(-1));

		assertEquals("El cupo total no puede ser negativo", ex.getMessage());
	}

	@Test
	void definirTotalPorDebajoDeLoReservadoLanzaExcepcionYNoModificaElTotal() {
		dia.definirTotal(10);
		dia.reservar(6);

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dia.definirTotal(5));

		assertEquals("No se puede bajar el cupo total por debajo de lo ya reservado", ex.getMessage());
		assertEquals(10, dia.getTotal());
	}

	@Test
	void definirTotalIgualAlReservadoEsValido() {
		dia.definirTotal(10);
		dia.reservar(6);

		dia.definirTotal(6);

		assertEquals(6, dia.getTotal());
		assertEquals(0, dia.getDisponibilidad());
	}

	@Test
	void definirTotalPorEncimaDeLoReservadoAmpliaLaDisponibilidad() {
		dia.definirTotal(10);
		dia.reservar(6);

		dia.definirTotal(20);

		assertEquals(14, dia.getDisponibilidad());
	}

	// VALIDAR TOTAL (se usa para validar un rango entero antes de modificar)
	@Test
	void validarTotalNoModificaElEstado() {
		dia.definirTotal(10);

		dia.validarTotal(3);

		assertEquals(10, dia.getTotal());
	}

	@Test
	void validarTotalNegativoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> dia.validarTotal(-5));
	}

	@Test
	void validarTotalPorDebajoDeLoReservadoLanzaExcepcion() {
		dia.definirTotal(10);
		dia.reservar(8);

		assertThrows(IllegalArgumentException.class, () -> dia.validarTotal(7));
	}

	// RESERVAR
	@Test
	void reservarDecrementaLaDisponibilidad() {
		dia.definirTotal(10);

		dia.reservar(4);

		assertEquals(4, dia.getReservado());
		assertEquals(6, dia.getDisponibilidad());
		assertEquals(10, dia.getTotal());
	}

	@Test
	void reservarTodoLoDisponibleEsValido() {
		dia.definirTotal(5);

		dia.reservar(5);

		assertEquals(0, dia.getDisponibilidad());
	}

	@Test
	void reservarVariasVecesAcumula() {
		dia.definirTotal(10);

		dia.reservar(3);
		dia.reservar(2);

		assertEquals(5, dia.getReservado());
	}

	@Test
	void reservarMasDeLoDisponibleLanzaExcepcionYNoModificaLasReservas() {
		dia.definirTotal(5);
		dia.reservar(3);

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dia.reservar(3));

		assertEquals("No hay cupo suficiente", ex.getMessage());
		assertEquals(3, dia.getReservado());
	}

	@Test
	void reservarSinCupoDefinidoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> dia.reservar(1));
	}

	// RESTAURAR
	@Test
	void restaurarLiberaLoReservado() {
		dia.definirTotal(10);
		dia.reservar(6);

		dia.restaurar(4);

		assertEquals(2, dia.getReservado());
		assertEquals(8, dia.getDisponibilidad());
	}

	@Test
	void restaurarTodoLoReservadoEsValido() {
		dia.definirTotal(10);
		dia.reservar(6);

		dia.restaurar(6);

		assertEquals(0, dia.getReservado());
		assertEquals(10, dia.getDisponibilidad());
	}

	@Test
	void restaurarMasDeLoReservadoLanzaExcepcionYNoModificaLasReservas() {
		dia.definirTotal(10);
		dia.reservar(2);

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> dia.restaurar(3));

		assertEquals("No se puede restaurar más de lo reservado", ex.getMessage());
		assertEquals(2, dia.getReservado());
	}

	@Test
	void restaurarSinReservasLanzaExcepcion() {
		dia.definirTotal(10);

		assertThrows(IllegalArgumentException.class, () -> dia.restaurar(1));
	}

	// CONSULTAS
	@Test
	void hayDisponibilidadEsVerdaderaSiLaCantidadEntra() {
		dia.definirTotal(10);
		dia.reservar(4);

		assertTrue(dia.hayDisponibilidad(6));
		assertTrue(dia.hayDisponibilidad(1));
	}

	@Test
	void hayDisponibilidadEsFalsaSiLaCantidadNoEntra() {
		dia.definirTotal(10);
		dia.reservar(4);

		assertFalse(dia.hayDisponibilidad(7));
	}

	@Test
	void puedeRestaurarEsVerdaderoSiHayReservasSuficientes() {
		dia.definirTotal(10);
		dia.reservar(4);

		assertTrue(dia.puedeRestaurar(4));
		assertTrue(dia.puedeRestaurar(1));
	}

	@Test
	void puedeRestaurarEsFalsoSiHayMenosReservasQueLoPedido() {
		dia.definirTotal(10);
		dia.reservar(4);

		assertFalse(dia.puedeRestaurar(5));
	}
}
