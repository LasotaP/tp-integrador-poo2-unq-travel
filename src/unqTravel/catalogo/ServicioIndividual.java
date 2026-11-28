package unqTravel.catalogo;

import java.time.LocalDate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import java.util.Map;

import unqTravel.catalogo.atributos.AtributoDinamico;
import unqTravel.catalogo.atributos.ServicioInvalidoException;


public class ServicioIndividual extends ServicioCatalogo {
    private String id;
    private String proveedor;
    private double precioBase;
    private Cupo cupo;
    private Direccion direccion;
    private final Map<String, AtributoDinamico> atributosDinamicos;
    
    // CONSTRUCTOR
    public ServicioIndividual(String id, String nombre, String descripcion, Direccion direccion, String proveedor, Categoria categoria, double precioBase, 
    		Cupo cupo, double descuentoPromocional) {
        super(nombre, descripcion, categoria, descuentoPromocional);
        validarTexto(id, "id");
        validarTexto(proveedor, "proveedor");
        validarNoNulo(categoria, "categoria");
        validarNoNulo(cupo, "cupo");
        validarPositivo(precioBase, "precioBase");
        
        this.id = id;
        this.direccion = direccion;
        this.proveedor = proveedor;
        this.cupo = cupo;
        this.precioBase = precioBase;
        this.atributosDinamicos = new HashMap<>();
    }

    // GETTERS
    @Override
    public double getPrecioBase() {
        return precioBase;
    }
    
    @Override
	public Integer cupoDisponible(LocalDate fecha) {
    	return this.cupo.getDisponibilidad(fecha);
	}
    
    @Override
    public boolean hayCupo(LocalDate fecIni, LocalDate fecFin,Integer cantidad) {
    	return  this.cupo.hayDisponibilidad(fecIni,fecFin,cantidad);
    }
    
    @Override
    public boolean contiene(Servicio servicio) {
    	return this == servicio;
    }
    
    // HELPERS
    
    // Agrega el atributo con su valor. Si ya existe uno con ese nombre lo reemplaza.
    public void agregarAtributoDinamico(AtributoDinamico atributo) {
        if (atributo == null) {
            throw new ServicioInvalidoException("El atributo no puede ser nulo");
        }
        atributosDinamicos.put(atributo.getNombre(), atributo);
    }
    
    @Override
    public void reservarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
    	this.getCupo().reservar(fecIni, fecFin ,cantidad);
    }
    
    @Override
    public void restaurarCupo(LocalDate fecIni, LocalDate fecFin, Integer cantidad) {
    	this.getCupo().restaurar(fecIni, fecFin ,cantidad);
    }
    
    private Cupo getCupo() {
    	return this.cupo;
    }

    // VALIDACION
    private void validarPositivo(double valor, String campo) {
        if (valor <= 0) {
            throw new ServicioInvalidoException("El campo " + campo + " debe ser positivo");
        }
    }

    public Map<String, AtributoDinamico> getAtributosDinamicos() {
        return Collections.unmodifiableMap(atributosDinamicos);
    }

    @Override
    public boolean validarServicio() {
        return atributosDinamicos.values().stream()
                .allMatch(AtributoDinamico::esValido);
    }

	public String getId() {
		return id;
	}

	public String getProveedor() {
		return proveedor;
	}
	
	public Direccion getDireccion() {
		return this.direccion;
	}

	@Override
	public List<ServicioIndividual> getServiciosIndividuales() {
		return List.of(this);
	}
	
	public Integer cupoTotal(LocalDate f)     { 
		return cupo.getTotal(f); 
	}
	
	public Integer cupoReservado(LocalDate f) { 
		return cupo.getReservado(f); 
	}
}
