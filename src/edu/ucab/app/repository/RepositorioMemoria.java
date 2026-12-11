package edu.ucab.app.repository;

import edu.ucab.app.exception.IdentificadorDuplicadoException;
import edu.ucab.app.model.Identificable;

public class RepositorioMemoria<T extends Identificable<ID>, ID> {
    private Object[] datos;
    private int contador;

    public RepositorioMemoria(int capacidadMaxima) {
        this.datos = new Object[capacidadMaxima];
        this.contador = 0;
    }

    public void guardar(T entidad) throws IdentificadorDuplicadoException {
        if (entidad == null) {
            throw new IllegalArgumentException("No se puede guardar un dato nulo.");
        }
        if (buscarPorId(entidad.getId()) != null) {
            throw new IdentificadorDuplicadoException("Ya existe un registro con el ID: " + entidad.getId());
        }
        if (contador >= datos.length) {
            throw new IllegalStateException("No hay más espacio en memoria.");
        }
        datos[contador] = entidad;
        contador++;
    }

    @SuppressWarnings("unchecked")
    public T buscarPorId(ID id) {
        if (id == null) {
            return null;
        }
        for (int i = 0; i < contador; i++) {
            T elemento = (T) datos[i];
            if (elemento.getId().equals(id)) {
                return elemento;
            }
        }
        return null;
    }

    public int getCantidadRegistros() {
        return contador;
    }

    @SuppressWarnings("unchecked")
    public T obtenerEnPosicion(int indice) {
        if (indice < 0) {
            return null;
        }
        if (indice >= contador) {
            return null;
        }
        return (T) datos[indice];
    }
}