package edu.ucab.app.repository;

import edu.ucab.app.model.Producto;

public class ProductoRepository extends RepositorioMemoria<Producto, String> {
    public ProductoRepository(int capacidadMaxima) {
        super(capacidadMaxima);
    }
}
