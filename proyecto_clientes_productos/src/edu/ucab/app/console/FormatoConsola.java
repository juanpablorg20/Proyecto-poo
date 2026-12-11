package edu.ucab.app.console;

import java.io.PrintStream;

/** Centraliza el formato y permite desactivar ANSI sin alterar los mensajes. */
public final class FormatoConsola {
    private static final String RESET = "\u001B[0m";
    private static final String CIAN = "\u001B[36;1m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";
    private final PrintStream salida;
    private final boolean colores;

    public FormatoConsola(PrintStream salida, boolean colores) {
        this.salida = salida;
        this.colores = colores;
    }

    public void titulo(String mensaje) { imprimir(CIAN, "\n=== " + mensaje + " ==="); }
    public void exito(String mensaje) { imprimir(VERDE, mensaje); }
    public void error(String mensaje) { imprimir(ROJO, "Error: " + mensaje); }
    public void aviso(String mensaje) { imprimir(AMARILLO, mensaje); }
    public void texto(String mensaje) { salida.println(mensaje); }

    private void imprimir(String color, String mensaje) {
        salida.println(colores ? color + mensaje + RESET : mensaje);
    }
}
