package com.pixelstudio.modelo.observer;

public interface SujetoObservable {
    void agregarObservador(Observador observador);
    void eliminarObservador(Observador observador);
    void notificarObservadores(EventoModelo evento);
}