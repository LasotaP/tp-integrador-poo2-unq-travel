package unqTravel.catalogo.atributos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import unqTravel.SetUpTest;

public class AtributoDinamicoTest extends SetUpTest {

	@Test
	public void constructorYGetters() {
		assertEquals("CapacidadMaxima", capacidadMaxima.getNombre());
		assertTrue(capacidadMaxima.esObligatorio());
		assertFalse(politicaMascotas.esObligatorio());
	}

	@Test
	public void nombreInvalidoLanzaExcepcion() {
		assertThrows(ServicioInvalidoException.class, () -> new AtributoDinamico(" ", true, new TipoTexto()));
	}

	@Test
	public void tipoNuloLanzaExcepcion() {
		assertThrows(ServicioInvalidoException.class, () -> new AtributoDinamico("Rating", true, null));
	}

	@Test
	public void setValorYTieneValor() {
		assertFalse(fechaApertura.tieneValor());

		fechaApertura.setValor("2026-11-12");

		assertTrue(fechaApertura.tieneValor());
		assertEquals("2026-11-12", fechaApertura.getValor());
	}

	@Test
	public void esValidoSinValorDependeDeLaObligatoriedad() {
		assertFalse(fechaApertura.esValido()); // obligatorio y sin valor
		assertTrue(notaInterna.esValido());    // opcional y sin valor
	}

	@Test
	public void esValidoConValorDeTipoConsistente() {
		assertTrue(capacidadMaxima.esValido());       // "4" es numerico
		assertFalse(superficieSinValor.esValido());   // obligatorio y sin valor
	}

	@Test
	public void noSePuedeAsignarUnValorInconsistenteConSuTipo() {
		assertThrows(ServicioInvalidoException.class, () -> capacidadMaxima.setValor("abc"));
		assertEquals("4", capacidadMaxima.getValor()); // el valor anterior se conserva
	}

	@Test
	public void noSePuedeCrearConUnValorInconsistenteConSuTipo() {
		assertThrows(ServicioInvalidoException.class, () -> new AtributoDinamico("Rating", true, new TipoNumerico(), "abc"));
	}

	@Test
	public void sePuedeCrearYaConValor() {
		AtributoDinamico atributo = new AtributoDinamico("Rating", true, new TipoNumerico(), "4.5");

		assertEquals("4.5", atributo.getValor());
		assertTrue(atributo.tieneValor());
		assertTrue(atributo.esValido());
	}

	@Test
	public void sePuedeLimpiarElValorYEntoncesUnObligatorioDejaDeSerValido() {
		capacidadMaxima.setValor(null);

		assertFalse(capacidadMaxima.tieneValor());
		assertFalse(capacidadMaxima.esValido());
	}

	@Test
	public void getTipoDevuelveElTipoDeclarado() {
		assertTrue(capacidadMaxima.getTipo() instanceof TipoNumerico);
		assertTrue(politicaMascotas.getTipo() instanceof TipoBooleano);
	}

}