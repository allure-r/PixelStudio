package com.pixelstudio.modelo.comando;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class GestorComandos {
    private final Deque<Comando> historialDeshacer = new ArrayDeque<>();
    private final Deque<Comando> historialRehacer = new ArrayDeque<>();

    public void ejecutarComando(Comando comando) {
        if (comando == null) {
            return;
        }
        comando.ejecutar();
        historialDeshacer.push(comando);
        historialRehacer.clear();
    }

    public Comando deshacer() {
        if (historialDeshacer.isEmpty()) {
            return null;
        }
        Comando comando = historialDeshacer.pop();
        comando.deshacer();
        historialRehacer.push(comando);
        return comando;
    }

    public Comando rehacer() {
        if (historialRehacer.isEmpty()) {
            return null;
        }
        Comando comando = historialRehacer.pop();
        comando.ejecutar();
        historialDeshacer.push(comando);
        return comando;
    }

    public boolean puedeDeshacer() {
        return !historialDeshacer.isEmpty();
    }

    public boolean puedeRehacer() {
        return !historialRehacer.isEmpty();
    }

    public int cantidadDeshacer() {
        return historialDeshacer.size();
    }

    public int cantidadRehacer() {
        return historialRehacer.size();
    }

    public List<String> descripcionesDeshacer(int limite) {
        List<String> lista = new ArrayList<>();
        for (Comando comando : historialDeshacer) {
            if (lista.size() >= limite) {
                break;
            }
            lista.add(comando.descripcion());
        }
        return lista;
    }

    public void limpiarHistorial() {
        historialDeshacer.clear();
        historialRehacer.clear();
    }
}