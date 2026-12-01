package unqTravel.catalogo.busqueda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;

import unqTravel.SetUpTest;

public class CatalogoServiciosTest extends SetUpTest {

	@Test
	public void addServicio() {
		CatalogoServicios nuevo = new CatalogoServicios();
		CriterioBusqueda todos = servicio -> true;
		assertTrue(nuevo.buscar(todos).isEmpty());

		nuevo.addServicio(hotel);

		assertEquals(List.of(hotel), nuevo.buscar(todos));
	}

	@Test
	public void buscarDevuelveSoloLosQueCumplenElCriterio() {
		CriterioBusqueda criterio = mock(CriterioBusqueda.class);
		when(criterio.cumpleCriterio(hotel)).thenReturn(true);
		when(criterio.cumpleCriterio(excursion)).thenReturn(true);

		assertEquals(List.of(hotel, excursion), catalogo.buscar(criterio));

	}

	@Test
	public void getServiciosIndividualesIncluyeLosQueEstanDentroDePaquetes() {
		CatalogoServicios nuevo = new CatalogoServicios();
		nuevo.addServicio(paqueteGranTour); // granTour > (escapada > hotel, excursion), vuelo

		assertEquals(List.of(hotel, excursion, vuelo), nuevo.getServiciosIndividuales());
	}

	@Test
	public void getServiciosIndividualesNoRepiteUnServicioQueApareceVariasVeces() {
		CatalogoServicios nuevo = new CatalogoServicios();
		nuevo.addServicio(hotel);            // suelto...
		nuevo.addServicio(paqueteEscapada);  // ...y dentro de un paquete (hotel y excursion)

		assertEquals(List.of(hotel, excursion), nuevo.getServiciosIndividuales());
	}

	@Test
	public void unCatalogoVacioNoTieneServiciosIndividuales() {
		assertTrue(new CatalogoServicios().getServiciosIndividuales().isEmpty());
	}
}