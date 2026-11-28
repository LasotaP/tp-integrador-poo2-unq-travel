package unqTravel.catalogo;

import unqTravel.catalogo.atributos.ServicioInvalidoException;

/**
 * Superclase abstracta que reune el comportamiento comun de ServicioIndividual
 * (Leaf) y PaqueteTuristico (Composite).
 *
 * La interfaz Servicio sigue siendo el contrato (Component) que ven los clientes;
 * esta clase solo evita duplicar codigo.
 *
 * Template Method: getPrecioFinal() define la formula y delega en la operacion
 * primitiva getPrecioBase(), que cada subclase implementa a su manera.
 */
public abstract class ServicioCatalogo implements Servicio {
    private final String nombre;
    private final String descripcion; 
    private final Categoria categoria;
    private final double descuentoPromocional; // fraccion entre 0 y 1 (0.10 = 10 %)

    protected ServicioCatalogo(String nombre, String descripcion, Categoria categoria,
                               double descuentoPromocional) {
        validarTexto(nombre, "nombre");
        validarTexto(descripcion, "descripcion");
        validarFraccion(descuentoPromocional, "descuentoPromocional");
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.descuentoPromocional = descuentoPromocional;
    }

    // GETTERS
    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public String getDescripcion() {
        return descripcion;
    }

    @Override
    public Categoria getCategoria() {
        return categoria;
    }

    @Override
    public double getDescuentoPromocional() {
        return descuentoPromocional;
    }

    // TEMPLATE METHOD
    @Override
    public double getPrecioFinal() {
        return getPrecioBase() * (1.0 - descuentoPromocional);
    }

    // VALIDACIONES COMPARTIDAS
    protected static void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ServicioInvalidoException("El campo " + campo + " es obligatorio");
        }
    }

    protected static void validarNoNulo(Object valor, String campo) {
        if (valor == null) {
            throw new ServicioInvalidoException("El campo " + campo + " es obligatorio");
        }
    }

    protected static void validarFraccion(double valor, String campo) {
        if (valor < 0 || valor > 1) {
            throw new ServicioInvalidoException("El campo " + campo + " debe estar entre 0 y 1");
        }
    }
}
