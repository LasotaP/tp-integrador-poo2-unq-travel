package unqTravel.reportes.formato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import unqTravel.SetUpTest;
import unqTravel.catalogo.Categoria;
import unqTravel.catalogo.ServicioIndividual;
import unqTravel.reportes.FilaExposicion;
import unqTravel.reportes.FilaOcupacion;
import unqTravel.reportes.FilaServicioReservado;
import unqTravel.reportes.ReporteExposicionProveedor;
import unqTravel.reportes.ReporteMasReservados;
import unqTravel.reportes.ReporteOcupacionCupo;

public class FormatosReporteTest extends SetUpTest {

	private ReporteMasReservados masReservados;
	private ReporteOcupacionCupo ocupacion;
	private ReporteExposicionProveedor exposicion;

	@BeforeEach
	public void armarReportes() {
		masReservados = new ReporteMasReservados(List.of(
				new FilaServicioReservado(hotel, 4, 15000.0),
				new FilaServicioReservado(excursion, 2, 4000.0)));
		ocupacion = new ReporteOcupacionCupo(desde, hasta, List.of(
				new FilaOcupacion(Categoria.ALOJAMIENTO, 60, 12)));
		exposicion = new ReporteExposicionProveedor(List.of(
				new FilaExposicion("Operador Norte", 3, 60.0)));
		
		
	}

	// ---- Texto plano (usa el separador de linea del sistema: se verifica con contains) ----
 


	@Test
	public void textoPlanoMasReservados() {
		String salida = masReservados.aceptar(formatoTexto);

		assertTrue(salida.contains("Servicios más reservados"));
		assertTrue(salida.contains("1. Noche de Hotel Central | unidades: 4 | precio promedio: $15000.00"));
		assertTrue(salida.contains("2. Excursion Guiada Museo | unidades: 2 | precio promedio: $4000.00"));
	}

	@Test
	public void textoPlanoSubrayaElTituloConIgualesDeLaMismaLongitud() {
		String salida = exposicion.aceptar(formatoTexto);

		assertTrue(salida.contains("=".repeat(exposicion.getTitulo().length())));
	}

	// ---- CSV ----

	@Test
	public void csvMasReservados() {
		assertEquals("servicio,unidades,precioPromedio\n"
				+ "Noche de Hotel Central,4,15000.00\n"
				+ "Excursion Guiada Museo,2,4000.00\n", masReservados.aceptar(formatoCsv));
	}

	@Test
	public void csvOcupacion() {
		assertEquals("categoria,total,reservados,libres\nALOJAMIENTO,60,12,48\n", ocupacion.aceptar(formatoCsv));
	}

	@Test
	public void csvEscapaLosValoresConComasYComillas() {
		ReporteExposicionProveedor conCaracteresEspeciales = new ReporteExposicionProveedor(List.of(
				new FilaExposicion("Norte, S.A.", 1, 50.0),
				new FilaExposicion("El \"Gran\" Operador", 1, 50.0)));

		assertEquals("proveedor,servicios,porcentaje\n"
				+ "\"Norte, S.A.\",1,50.0\n"
				+ "\"El \"\"Gran\"\" Operador\",1,50.0\n", conCaracteresEspeciales.aceptar(formatoCsv));
	}

	@Test
	public void csvExposicion() {
		assertEquals("proveedor,servicios,porcentaje\nOperador Norte,3,60.0\n", exposicion.aceptar(formatoCsv));
	}


	// ---- HTML ----

	@Test
	public void htmlMasReservados() {
		String salida = masReservados.aceptar(formatoHtml);

		assertTrue(salida.contains("<h1>Servicios más reservados</h1>"));
		assertTrue(salida.contains("<th>Servicio</th><th>Unidades</th><th>Precio promedio</th>"));
		assertTrue(salida.contains("<tr><td>Noche de Hotel Central</td><td>4</td><td>$15000.00</td></tr>"));
		assertTrue(salida.endsWith("</table>\n"));
	}

	@Test
	public void htmlEscapaLosCaracteresEspeciales() {
		ReporteExposicionProveedor conCaracteresEspeciales = new ReporteExposicionProveedor(List.of(
				new FilaExposicion("Q&A <Tours> \"VIP\"", 1, 100.0)));

		String salida = conCaracteresEspeciales.aceptar(formatoHtml);

		assertTrue(salida.contains("<td>Q&amp;A &lt;Tours&gt; &quot;VIP&quot;</td>"));
	}

	@Test
	public void htmlOcupacion() {
		String salida = ocupacion.aceptar(formatoHtml);

		assertTrue(salida.contains("<tr><td>ALOJAMIENTO</td><td>60</td><td>12</td><td>48</td></tr>"));
	}

	@Test
	public void htmlExposicion() {
		String salida = exposicion.aceptar(formatoHtml);

		assertTrue(salida.contains("<tr><td>Operador Norte</td><td>3</td><td>60.0%</td></tr>"));
	}

}