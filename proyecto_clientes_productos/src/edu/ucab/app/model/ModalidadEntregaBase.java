package edu.ucab.app.model;

// Parte común de las modalidades (DRY): guardan su nombre y validan el
// subtotal antes de calcular. Las subclases solo definen su fórmula.
public abstract class ModalidadEntregaBase implements ModalidadEntrega {

    private final String nombre;

    protected ModalidadEntregaBase(String nombre) {
        this.nombre = Validaciones.textoNoVacio("nombre", nombre).toUpperCase(java.util.Locale.ROOT);
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    // Método plantilla: valida y luego delega la fórmula a la subclase.
    @Override
    public final double calcularCosto(double subtotal) {
        if (subtotal < 0 || Double.isNaN(subtotal) || Double.isInfinite(subtotal)) {
            throw new IllegalArgumentException("El subtotal no puede ser negativo: " + subtotal);
        }
        return costoPara(subtotal);
    }

    protected abstract double costoPara(double subtotal);

    @Override
    public String toString() {
        return nombre;
    }
}
