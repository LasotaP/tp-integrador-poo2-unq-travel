package unqTravel.catalogo;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CupoSin2MapsTest {

	private static final LocalDate D1 = LocalDate.of(2027, 1, 10);
	private static final LocalDate D2 = LocalDate.of(2027, 1, 11);
	private static final LocalDate D3 = LocalDate.of(2027, 1, 12);
	private static final LocalDate D4 = LocalDate.of(2027, 1, 13);

	private CupoSin2Maps cupo;

	@BeforeEach
	void setUp() {
		cupo = new CupoSin2Maps();
	}
 
	// FECHAS SIN CUPO
	@Test
	void unaFechaSinCupoDefinidoTieneTodoEnCero() {
		assertEquals(0, cupo.getTotal(D1));
		assertEquals(0, cupo.getReservado(D1));
		assertEquals(0, cupo.getDisponibilidad(D1));
	}

	@Test
	void consultarUnaFechaNoAlteraElCupoDeEsaFecha() {
		cupo.getTotal(D1);
		cupo.getReservado(D1);
		cupo.getDisponibilidad(D1);

		cupo.definirTotal(D1, 5);

		assertEquals(5, cupo.getTotal(D1));
		assertEquals(0, cupo.getReservado(D1));
	}

	// DEFINIR TOTAL (UNA FECHA)
	@Test
	void definirTotalParaUnaFechaSoloAfectaEsaFecha() {
		cupo.definirTotal(D1, 10);

		assertEquals(10, cupo.getTotal(D1));
		assertEquals(10, cupo.getDisponibilidad(D1));
		assertEquals(0, cupo.getTotal(D2));
	}

	@Test
	void definirTotalDosVecesReemplazaElValorAnterior() {
		cupo.definirTotal(D1, 10);
		cupo.definirTotal(D1, 4);

		assertEquals(4, cupo.getTotal(D1));
	}

	@Test
	void definirTotalConFechaNulaLanzaExcepcion() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(null, 10));

		assertEquals("La fecha y la cantidad son obligatorias", ex.getMessage());
	}

	@Test
	void definirTotalConCantidadNulaLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, null));
	}

	@Test
	void definirTotalNegativoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, -1));
	}

	@Test
	void definirTotalPorDebajoDeLoReservadoLanzaExcepcion() {
		cupo.definirTotal(D1, 10);
		cupo.reservar(D1, D1, 6);

		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, 5));
		assertEquals(10, cupo.getTotal(D1));
	}

	@Test
	void definirTotalIgualALoReservadoEsValido() {
		cupo.definirTotal(D1, 10);
		cupo.reservar(D1, D1, 6);

		cupo.definirTotal(D1, 6);

		assertEquals(6, cupo.getTotal(D1));
		assertEquals(0, cupo.getDisponibilidad(D1));
	}

	// DEFINIR TOTAL (RANGO)
	@Test
	void definirTotalParaUnRangoAfectaTodosLosDiasInclusive() {
		cupo.definirTotal(D1, D3, 8);

		assertEquals(8, cupo.getTotal(D1));
		assertEquals(8, cupo.getTotal(D2));
		assertEquals(8, cupo.getTotal(D3));
		assertEquals(0, cupo.getTotal(D4));
	}

	@Test
	void definirTotalParaUnRangoDeUnSoloDiaFunciona() {
		cupo.definirTotal(D1, D1, 3);

		assertEquals(3, cupo.getTotal(D1));
		assertEquals(0, cupo.getTotal(D2));
	}

	@Test
	void definirTotalParaUnRangoEsAtomicoSiAlgunDiaNoEsValido() {
		cupo.definirTotal(D1, D3, 10);
		cupo.reservar(D2, D2, 7);

		// D2 tiene 7 reservadas, bajar a 5 no es válido: no debe cambiar ningún día
		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, D3, 5));

		assertEquals(10, cupo.getTotal(D1));
		assertEquals(10, cupo.getTotal(D2));
		assertEquals(10, cupo.getTotal(D3));
	}

	@Test
	void definirTotalParaUnRangoNoDejaRastroSiFallaEnUnDiaSinCupoPrevio() {
		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, D3, -1));

		assertEquals(0, cupo.getTotal(D1));
		assertEquals(0, cupo.getTotal(D2));
		assertEquals(0, cupo.getTotal(D3));
	}

	@Test
	void definirTotalParaUnRangoConFinAnteriorAlInicioLanzaExcepcion() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> cupo.definirTotal(D3, D1, 5));

		assertEquals("La fecha de fin no puede ser anterior a la de inicio", ex.getMessage());
	}

	@Test
	void definirTotalParaUnRangoConFechasNulasLanzaExcepcion() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> cupo.definirTotal(null, D1, 5));
		assertEquals("Las fechas son obligatorias", ex.getMessage());

		assertThrows(IllegalArgumentException.class, () -> cupo.definirTotal(D1, null, 5));
	}

	// HAY DISPONIBILIDAD
	@Test
	void hayDisponibilidadEsVerdaderaSiTodosLosDiasTienenLugar() {
		cupo.definirTotal(D1, D3, 5);

		assertTrue(cupo.hayDisponibilidad(D1, D3, 5));
	}

	@Test
	void hayDisponibilidadEsFalsaSiAlgunDiaDelRangoNoTieneLugar() {
		cupo.definirTotal(D1, D3, 5);
		cupo.reservar(D2, D2, 3);

		assertFalse(cupo.hayDisponibilidad(D1, D3, 3));
	}

	@Test
	void hayDisponibilidadEsFalsaSiAlgunDiaDelRangoNoTieneCupoDefinido() {
		cupo.definirTotal(D1, D2, 5);

		assertFalse(cupo.hayDisponibilidad(D1, D3, 1));
	}

	@Test
	void hayDisponibilidadConCantidadNulaLanzaExcepcion() {
		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> cupo.hayDisponibilidad(D1, D2, null));

		assertEquals("La cantidad debe ser mayor a 0", ex.getMessage());
	}

	@Test
	void hayDisponibilidadConCantidadCeroONegativaLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.hayDisponibilidad(D1, D2, 0));
		assertThrows(IllegalArgumentException.class, () -> cupo.hayDisponibilidad(D1, D2, -2));
	}

	@Test
	void hayDisponibilidadConRangoInvalidoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.hayDisponibilidad(D3, D1, 1));
		assertThrows(IllegalArgumentException.class, () -> cupo.hayDisponibilidad(null, D1, 1));
	}

	@Test
	void hayDisponibilidadIndividualCompruebaUnSoloDia() {
		cupo.definirTotal(D1, 5);
		cupo.reservar(D1, D1, 3);

		assertTrue(cupo.hayDisponibilidadIndividual(D1, 2));
		assertFalse(cupo.hayDisponibilidadIndividual(D1, 3));
		assertFalse(cupo.hayDisponibilidadIndividual(D2, 1));
	}

	// RESERVAR
	@Test
	void reservarIncrementaLoReservadoEnTodosLosDiasDelRango() {
		cupo.definirTotal(D1, D3, 10);

		cupo.reservar(D1, D2, 4);

		assertEquals(4, cupo.getReservado(D1));
		assertEquals(4, cupo.getReservado(D2));
		assertEquals(0, cupo.getReservado(D3));
		assertEquals(6, cupo.getDisponibilidad(D1));
		assertEquals(10, cupo.getDisponibilidad(D3));
	}

	@Test
	void reservarVariasVecesAcumulaLasReservas() {
		cupo.definirTotal(D1, 10);

		cupo.reservar(D1, D1, 3);
		cupo.reservar(D1, D1, 2);

		assertEquals(5, cupo.getReservado(D1));
	}

	@Test
	void reservarSinCupoSuficienteLanzaExcepcion() {
		cupo.definirTotal(D1, 2);

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> cupo.reservar(D1, D1, 3));

		assertEquals("No hay cupo suficiente", ex.getMessage());
	}

	@Test
	void reservarEsAtomicoSiAlgunDiaNoTieneCupo() {
		cupo.definirTotal(D1, 5);
		cupo.definirTotal(D2, 1);

		assertThrows(IllegalArgumentException.class, () -> cupo.reservar(D1, D2, 2));

		assertEquals(0, cupo.getReservado(D1));
		assertEquals(0, cupo.getReservado(D2));
	}

	@Test
	void reservarSobreUnaFechaSinCupoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.reservar(D1, D1, 1));
	}

	@Test
	void reservarConCantidadInvalidaLanzaExcepcion() {
		cupo.definirTotal(D1, 5);

		assertThrows(IllegalArgumentException.class, () -> cupo.reservar(D1, D1, 0));
		assertThrows(IllegalArgumentException.class, () -> cupo.reservar(D1, D1, null));
	}

	// RESTAURAR
	@Test
	void restaurarLiberaLoReservadoEnTodosLosDiasDelRango() {
		cupo.definirTotal(D1, D2, 10);
		cupo.reservar(D1, D2, 6);

		cupo.restaurar(D1, D2, 4);

		assertEquals(2, cupo.getReservado(D1));
		assertEquals(2, cupo.getReservado(D2));
		assertEquals(8, cupo.getDisponibilidad(D1));
	}

	@Test
	void restaurarTodoLoReservadoDejaElCupoComoAntes() {
		cupo.definirTotal(D1, 10);
		cupo.reservar(D1, D1, 6);

		cupo.restaurar(D1, D1, 6);

		assertEquals(0, cupo.getReservado(D1));
		assertEquals(10, cupo.getDisponibilidad(D1));
	}

	@Test
	void restaurarMasDeLoReservadoLanzaExcepcion() {
		cupo.definirTotal(D1, 10);
		cupo.reservar(D1, D1, 2);

		IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
				() -> cupo.restaurar(D1, D1, 3));

		assertEquals("No se puede restaurar más de lo reservado", ex.getMessage());
		assertEquals(2, cupo.getReservado(D1));
	}

	@Test
	void restaurarEsAtomicoSiAlgunDiaTieneMenosReservasQueLasPedidas() {
		cupo.definirTotal(D1, D2, 10);
		cupo.reservar(D1, D1, 5);
		cupo.reservar(D2, D2, 1);

		assertThrows(IllegalArgumentException.class, () -> cupo.restaurar(D1, D2, 3));

		assertEquals(5, cupo.getReservado(D1));
		assertEquals(1, cupo.getReservado(D2));
	}

	@Test
	void restaurarSobreUnaFechaSinReservasLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.restaurar(D1, D1, 1));
	}

	@Test
	void restaurarConCantidadInvalidaLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.restaurar(D1, D1, 0));
		assertThrows(IllegalArgumentException.class, () -> cupo.restaurar(D1, D1, null));
	}

	@Test
	void restaurarConRangoInvalidoLanzaExcepcion() {
		assertThrows(IllegalArgumentException.class, () -> cupo.restaurar(D3, D1, 1));
	}

	// DESPUÉS DE LIBERAR SE PUEDE VOLVER A RESERVAR
	@Test
	void despuesDeRestaurarSePuedeVolverAReservar() {
		cupo.definirTotal(D1, 2);
		cupo.reservar(D1, D1, 2);
		assertFalse(cupo.hayDisponibilidad(D1, D1, 1));

		cupo.restaurar(D1, D1, 2);

		assertTrue(cupo.hayDisponibilidad(D1, D1, 2));
	}
}
