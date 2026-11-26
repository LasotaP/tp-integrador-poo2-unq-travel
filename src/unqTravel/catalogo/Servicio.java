package unqTravel.catalogo;

import java.time.*;

import java.util.List;

public interface Servicio{
	String getNombre();
    String getDescripcion();
    Integer cupoDisponible(LocalDate fecha);
    boolean contiene(Servicio servicio);
    Categoria getCategoria();
    boolean hayCupo(LocalDate fecIni, LocalDate fecFin,Integer cantidad);
    void reservarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad);
    void restaurarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad);
    double getPrecioBase();
    double getDescuentoPromocional();
    double getPrecioFinal();
    boolean validarServicio();
    // Composite: devuelve los servicios individuales que hay "debajo" (él mismo, si es individual).
    List<ServicioIndividual> getServiciosIndividuales();
}
