package unqTravel.catalogo.busqueda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import unqTravel.catalogo.Servicio;
import unqTravel.catalogo.ServicioIndividual;

public class CatalogoServicios {
	
	private List<Servicio> servicios = new ArrayList<>();
	
	public void addServicio(Servicio servicio) {
		servicios.add(servicio);
	}
	
	public List<Servicio> buscar(CriterioBusqueda criterio){
		return servicios.stream()
						.filter(s -> criterio.cumpleCriterio(s))
						.collect(Collectors.toList());
	}
	
	
	// Todos los servicios individuales del catálogo, incluyendo los que están dentro de paquetes.
	// Si un mismo servicio aparece en varios paquetes se devuelve una sola vez (comparación por identidad).
	public List<ServicioIndividual> getServiciosIndividuales() {
		Set<ServicioIndividual> vistos = Collections.newSetFromMap(new IdentityHashMap<>());
		return servicios.stream()
				.flatMap(s -> s.getServiciosIndividuales().stream())
				.filter(vistos::add)
				.collect(Collectors.toList());
	}
}
