package unqTravel.catalogo.atributos;

public class AtributoDinamico {
    private final String nombre;
    private final boolean obligatorio;
    private final TipoValor tipo;
    private String valor;

    public AtributoDinamico(String nombre, boolean obligatorio, TipoValor tipo) {
        this(nombre, obligatorio, tipo, null);   // atributo declarado, todavía sin valor
    }

    public AtributoDinamico(String nombre, boolean obligatorio, TipoValor tipo, String valor) {
        validarTexto(nombre, "nombre");
        validarNoNulo(tipo, "tipo");
        this.nombre = nombre;
        this.obligatorio = obligatorio;
        this.tipo = tipo;                 // tiene que asignarse antes de validar el valor
        validarConsistencia(valor);
        this.valor = valor;
    }

    private void validarConsistencia(String valor) {
        if (valor != null && !tipo.esConsistente(valor)) {
            throw new ServicioInvalidoException(
                "El valor '" + valor + "' no es consistente con el tipo del atributo " + nombre);
        }
    }
    

    public String getNombre() { return nombre; }
    public boolean esObligatorio() { return obligatorio; }
    public TipoValor getTipo() { return tipo; }
    public String getValor() { return valor; }

    public void setValor(String valor) {
    	validarConsistencia(valor);
        this.valor = valor;
    }

    public boolean tieneValor() {
        return valor != null;
    }

    public boolean esValido() {
        if (!tieneValor()) {
            return !obligatorio;
        }
        return tipo.esConsistente(valor);
    }

    private void validarTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new ServicioInvalidoException("El campo " + campo + " es obligatorio");
        }
    }

    private void validarNoNulo(Object valor, String campo) {
        if (valor == null) {
            throw new ServicioInvalidoException("El campo " + campo + " es obligatorio");
        }
    }
}