package com.pixelstudio.vista;

import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;

public class ObservadorInterfaz implements Observador {
    private final JLabel etiquetaEstado;

    public ObservadorInterfaz(JLabel etiquetaEstado) {
        this.etiquetaEstado = etiquetaEstado;
    }
    @Override
    public void actualizar(EventoModelo evento) {
        if (evento.getMensaje().isEmpty()) {
            return;
        }
        Runnable cambio = () ->etiquetaEstado.setText("  Estado: " + evento.getMensaje());
        if (SwingUtilities.isEventDispatchThread()) {
            cambio.run();
        } else {
            SwingUtilities.invokeLater(cambio);
        }
    }
}