package edu.ucab.app.model;

public class EstadoPedido {
        public static final String Creado = "Creado";
        public static final String Confirmado = "Confirmado";
        public static final String Procesado = "Procesado";
        public static final String Cancelado = "Cancelado";

        private String estadoActual;

        public EstadoPedido() {
            this.estadoActual = Creado;
        }

        public String getEstadoActual() {
            return estadoActual;
        }

        public void setEstadoActual(String nuevoEstado) {
            if (Creado.equals(nuevoEstado)) {
                this.estadoActual = nuevoEstado;
                return;
            }
            if (Confirmado.equals(nuevoEstado)) {
                this.estadoActual = nuevoEstado;
                return;
            }
            if (Procesado.equals(nuevoEstado)) {
                this.estadoActual = nuevoEstado;
                return;
            }
            if (Cancelado.equals(nuevoEstado)) {
                this.estadoActual = nuevoEstado;
                return;
            }
            throw new IllegalArgumentException("Estado no valido: " + nuevoEstado);
        }

        public String toString() {
            return estadoActual;
        }
    }
