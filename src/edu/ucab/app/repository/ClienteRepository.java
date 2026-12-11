package edu.ucab.app.repository;

import edu.ucab.app.model.Cliente;

public class ClienteRepository extends RepositorioMemoria<Cliente, String> {
    public ClienteRepository(int capacidadMaxima) {
        super(capacidadMaxima);
    }
}