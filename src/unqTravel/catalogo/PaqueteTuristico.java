package unqTravel.catalogo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import unqTravel.catalogo.atributos.ServicioInvalidoException;

public class PaqueteTuristico extends ServicioCatalogo {
    private List<Servicio> servicios;

    // CONSTRUCTOR
    public PaqueteTuristico (String nombre, Categoria categoria, String descripcion, double descuentoPromocional){
        super(nombre, descripcion, categoria, descuentoPromocional);
        this.servicios = new ArrayList<>();
    }

    // GETTERS
    @Override
    public Integer cupoDisponible(LocalDate fecha) {
        return servicios.stream()
                .mapToInt(s -> s.cupoDisponible(fecha))
                .min()
                .orElse(0);
    }

    @Override
    public double getPrecioBase() {
        return servicios.stream().mapToDouble(Servicio::getPrecioFinal).sum();
    }
    
    @Override
    public boolean hayCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
        return !servicios.isEmpty()
                && servicios.stream().allMatch(s -> s.hayCupo(fecIni, fecFin, cantidad));
    }
    
    @Override
    public void reservarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
        if (!hayCupo(fecIni, fecFin, cantidad)) {
            throw new IllegalArgumentException("No hay cupo suficiente");
        }
        List<Servicio> reservados = new ArrayList<>();
        try {
            for (Servicio s : servicios) {
                s.reservarCupo(fecIni, fecFin, cantidad);
                reservados.add(s);
            }
        } catch (RuntimeException e) {
            reservados.forEach(s -> s.restaurarCupo(fecIni, fecFin, cantidad));
            throw e;
        };
    }
    
    @Override
    public void restaurarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
        servicios.forEach(s -> s.restaurarCupo(fecIni, fecFin, cantidad));
    }
    
    // HELPERS
    public void addServicio(Servicio servicio) {
        if (servicio == null) {
            throw new ServicioInvalidoException("El servicio no puede ser nulo");
        }
        if (servicio.contiene(this)) {
            throw new ServicioInvalidoException("Un paquete no puede contenerse a sí mismo");
        }
        servicios.add(servicio);
    }
    
    @Override
    public boolean contiene(Servicio servicio) {
        return this == servicio || servicios.stream().anyMatch(s -> s.contiene(servicio));
    }

    // VALIDACION
    @Override
    public boolean validarServicio() {
        return !servicios.isEmpty()
            && servicios.stream().allMatch(Servicio::validarServicio);
    }
    
    @Override
    public List<ServicioIndividual> getServiciosIndividuales() {
        return servicios.stream()
                .flatMap(s -> s.getServiciosIndividuales().stream())
                .collect(Collectors.toList());
    }

}
