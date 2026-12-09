package com.pixelstudio.util;

public class ValidadorDatos {
    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esIdentificadorValido(int id) {
        return id > 0;
    }

    public static boolean esContenidoValido(String contenido) {
        return contenido != null && !contenido.trim().isEmpty();
    }

    public static boolean esNumeroPositivo(int numero) {
        return numero > 0;
    }
}