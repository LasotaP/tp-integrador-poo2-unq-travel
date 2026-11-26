package unqTravel;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import unqTravel.catalogo.Categoria;
import unqTravel.catalogo.Servicio;
import unqTravel.catalogo.ServicioIndividual;
import unqTravel.catalogo.busqueda.CatalogoServicios;
import unqTravel.reportes.FilaServicioReservado;
import unqTravel.reportes.ReporteExposicionProveedor;
import unqTravel.reportes.ReporteMasReservados;
import unqTravel.reportes.ReporteOcupacionCupo;
import unqTravel.reportes.FilaExposicion;
import unqTravel.reportes.FilaOcupacion;
import unqTravel.reserva.ItemReserva;
import unqTravel.reserva.Reserva;




public class UnqTravel {
	private List<Reserva> reservas;
	private final CatalogoServicios catalogo;
	
	public UnqTravel(CatalogoServicios catalogo) {
		this.reservas = new ArrayList<>();
		this.catalogo = Objects.requireNonNull(catalogo, "El catálogo no puede ser nulo");
	}
	  public ReporteMasReservados generarReporteServiciosMasReservados(LocalDate desde, LocalDate hasta) {
		  validarPeriodo(desde, hasta);

	        // agrupa los ítems vendidos por servicio.
	        // El resultado es un mapa: cada Servicio apunta a la lista de ItemReserva que lo compraron.
	        Map<Servicio, List<ItemReserva>> porServicio = reservas.stream()

	            // Me quedo solo con las reservas que cuentan como venta
	            // (descarto canceladas y pendientes)
	            .filter(r-> r.estaPagada())

	            // Convierto "una secuencia de reservas" en "una secuencia de ítems":
	            // junta todos los ítems de todas las reservas en un único flujo
	            .flatMap(r -> r.getItemsReserva().stream())

	         // Me quedo solo con los ítems que se solapan con el período [desde, hasta] (ambas fechas inclusive):
	         // basta con que algún día del ítem caiga dentro del período.
	            .filter(i -> i.estaEnPeriodo(desde,hasta))

	            // Agrupo los ítems según su servicio
	            .collect(Collectors.groupingBy(ItemReserva::getServicio));

	        // PASO 2: armar una fila del reporte por cada servicio
	        List<FilaServicioReservado> filas = new ArrayList<>();
	        for (Map.Entry<Servicio, List<ItemReserva>> e : porServicio.entrySet()) {

	            // Total de unidades vendidas de este servicio (suma de las cantidades de sus ítems)
	            int unidades = e.getValue().stream().mapToInt(ItemReserva::getCantidadPasajeros).sum();

	            // Total de plata cobrada por este servicio (suma del costo de sus ítems)
	            double recaudado = e.getValue().stream().mapToDouble(ItemReserva::costoTotalaItem).sum();

	            // Fila: servicio, unidades y precio promedio cobrado (plata total / unidades)
	            filas.add(new FilaServicioReservado(e.getKey(), unidades, recaudado / unidades));
	        }

	        // ordena de mayor a menor cantidad de unidades
	        // (compara por unidades y .reversed() invierte el orden)
	        filas.sort(Comparator.comparingInt(FilaServicioReservado::getUnidadesVendidas).reversed());

	        // devuelve el reporte con los datos ya armados
	        return new ReporteMasReservados(filas);
	    }
	    
	    
	// Registra una reserva en el sistema para que pueda ser tenida en cuenta
	// en los reportes (por ejemplo, el de servicios más reservados).
	public void addReserva(Reserva reserva) {
	    this.reservas.add(reserva);
	}

	// Genera el reporte de ocupación y cupo disponible por categoría
	// para el período [desde, hasta] (ambas fechas inclusive).
	// Solo se cuentan servicios individuales: los paquetes comparten el cupo de sus componentes
	// y contarlos duplicaría los números.
	public ReporteOcupacionCupo generarReporteOcupacion(LocalDate desde, LocalDate hasta) {
		validarPeriodo(desde, hasta);

		Map<Categoria, List<ServicioIndividual>> porCategoria = catalogo.getServiciosIndividuales().stream()
				.collect(Collectors.groupingBy(ServicioIndividual::getCategoria, LinkedHashMap::new, Collectors.toList()));

		List<FilaOcupacion> filas = new ArrayList<>();
		porCategoria.forEach((categoria, servicios) -> {
			int total = servicios.stream()
					.mapToInt(s -> desde.datesUntil(hasta.plusDays(1)).mapToInt(s::cupoTotal).sum())
					.sum();
			int reservados = servicios.stream()
					.mapToInt(s -> desde.datesUntil(hasta.plusDays(1)).mapToInt(s::cupoReservado).sum())
					.sum();
			filas.add(new FilaOcupacion(categoria, total, reservados));
		});

		// Todavía no tiene formato: eso se elige después con reporte.aceptar(formato).
		return new ReporteOcupacionCupo(desde, hasta, filas);
	}

	// Genera el reporte de exposición por proveedor: qué porcentaje del catálogo
	// depende de cada operador, para medir el riesgo de concentración.
	public ReporteExposicionProveedor generarReporteExposicion() {
		List<ServicioIndividual> individuales = catalogo.getServiciosIndividuales();
		int total = individuales.size();

		Map<String, Long> porProveedor = individuales.stream()
				.collect(Collectors.groupingBy(ServicioIndividual::getProveedor, LinkedHashMap::new, Collectors.counting()));

		List<FilaExposicion> filas = new ArrayList<>();
		porProveedor.forEach((proveedor, cant) ->
				filas.add(new FilaExposicion(proveedor, cant.intValue(), cant * 100.0 / total)));

		// Mayor porcentaje primero: los proveedores de los que más depende el catálogo.
		filas.sort(Comparator.comparingDouble(FilaExposicion::getPorcentaje).reversed());
		return new ReporteExposicionProveedor(filas);
	}

	private void validarPeriodo(LocalDate desde, LocalDate hasta) {
	    if (desde == null || hasta == null) {
	        throw new IllegalArgumentException("El período es obligatorio");
	    }
	    if (hasta.isBefore(desde)) {
	        throw new IllegalArgumentException("La fecha 'hasta' no puede ser anterior a la fecha 'desde'");
	    }
	}

}
