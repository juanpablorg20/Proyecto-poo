package edu.ucab.app.model;

import edu.ucab.app.exception.ModalidadEntregaInvalidaException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Fábrica/registro de modalidades: convierte el nombre que escribe el
// usuario en la estrategia correspondiente. Se pueden registrar modalidades
// nuevas sin modificar Pedido ni PedidoService (OCP).
public class CatalogoModalidades {

    private final Map<String, ModalidadEntrega> modalidades = new LinkedHashMap<>();

    // Catálogo con las tres modalidades del enunciado.
    public static CatalogoModalidades porDefecto() {
        CatalogoModalidades catalogo = new CatalogoModalidades();
        catalogo.registrar(new RetiroEnTienda());
        catalogo.registrar(new EntregaEstandar());
        catalogo.registrar(new EntregaExpress());
        return catalogo;
    }

    public void registrar(ModalidadEntrega modalidad) {
        if (modalidad == null) {
            throw new IllegalArgumentException("La modalidad no puede ser nula");
        }
        String clave = clave(modalidad.getNombre());
        if (modalidades.containsKey(clave)) {
            throw new IllegalArgumentException("La modalidad " + clave + " ya está registrada");
        }
        modalidades.put(clave, modalidad);
    }

    // Acepta mayúsculas/minúsculas y espacios alrededor.
    public ModalidadEntrega obtener(String nombre) throws ModalidadEntregaInvalidaException {
        ModalidadEntrega modalidad = modalidades.get(clave(nombre));
        if (modalidad == null) {
            throw new ModalidadEntregaInvalidaException(nombre == null ? "(vacía)" : nombre.trim());
        }
        return modalidad;
    }

    public List<String> nombres() {
        return List.copyOf(new ArrayList<>(modalidades.keySet()));
    }

    private String clave(String nombre) {
        return nombre == null ? "" : nombre.trim().toUpperCase(Locale.ROOT);
    }
}
