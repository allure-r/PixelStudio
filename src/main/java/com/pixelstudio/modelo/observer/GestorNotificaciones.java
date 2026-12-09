package com.pixelstudio.modelo.observer;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.logging.Level;
import java.util.logging.Logger;

public class GestorNotificaciones implements SujetoObservable {
    private static final Logger LOG = Logger.getLogger(GestorNotificaciones.class.getName());
    private final List<Observador> observadores = new CopyOnWriteArrayList<>();
    
    @Override
    public void agregarObservador(Observador observador) {
        if (observador != null && !observadores.contains(observador)) {
            observadores.add(observador);
        }
    }
    @Override
    public void eliminarObservador(Observador observador) {
        observadores.remove(observador);
    }
    @Override
    public void notificarObservadores(EventoModelo evento) {
        for (Observador observador : observadores) {
            try {
                observador.actualizar(evento);
            } catch (RuntimeException e) {
                LOG.log(Level.WARNING, "Un observador falló al procesar " + evento, e);
            }
        }
    }

    public int cantidadObservadores() {
        return observadores.size();
    }
}