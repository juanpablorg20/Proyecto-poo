package edu.ucab.app.model;

public class Cliente implements Identificable<String> {
    private String id;
    private String nombre;
    private String direccion;

    public Cliente(String id, String nombre, String direccion) {
        if (id == null) {
            throw new IllegalArgumentException("El ID del cliente no puede ser nulo.");
        }
        if (id.trim().isEmpty()) {
            throw new IllegalArgumentException("El ID del cliente no puede estar vacio.");
        }
        this.id = id.trim();
        setNombre(nombre);
        setDireccion(direccion);
    }

    public String getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null) {
            throw new IllegalArgumentException("El nombre del cliente no puede ser nulo.");
        }
        if (nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombre = nombre.trim();
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        if (direccion == null) {
            throw new IllegalArgumentException("La direccion no puede ser nula.");
        }
        if (direccion.trim().isEmpty()) {
            throw new IllegalArgumentException("La direccion no puede estar vacia.");
        }
        this.direccion = direccion.trim();
    }


    public String toString() {
        return "edu.ucab.app.model.Cliente [ID=" + id + ", Nombre=" + nombre + ", Dirección=" + direccion + "]";
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (!(obj instanceof Cliente)) {
            return false;
        }
        Cliente otro = (Cliente) obj;
        return this.id.equals(otro.id);
    }
}