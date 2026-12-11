package edu.ucab.app.model;

public class Producto implements Identificable<String> {
    private String id;
    private String descripcion;
    private double precio;

    public Producto(String id, String descripcion, double precio) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del producto no puede ser nulo.");
        }
        if (id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del producto no puede estar vacío.");
        }
        this.id = id.trim();
        setDescripcion(descripcion);
        setPrecio(precio);
    }

    public String getId() {
        return id;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null) {
            throw new IllegalArgumentException("La descripcion no puede ser nula.");
        }
        if (descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripcion no puede estar vacia.");
        }
        this.descripcion = descripcion.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        this.precio = precio;
    }

    public String toString() {
        return "edu.ucab.app.model.Producto [ID=" + id + ", Descripcion=" + descripcion + ", Precio=" + precio + "]";
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Producto)) {
            return false;
        }
        Producto otro = (Producto) obj;
        return this.id.equals(otro.id);
    }
}
