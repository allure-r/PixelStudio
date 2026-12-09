package com.pixelstudio.vista;

import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.SwingWorker;

public class TareaConProgreso<T> extends SwingWorker<T, String> {
    public interface Avance {
        void reportar(int porcentaje, String mensaje);
    }
    @FunctionalInterface
    public interface Trabajo<R> {
        R ejecutar(Avance avance) throws Exception;
    }

    private final JProgressBar barra;
    private final JLabel etiqueta;
    private final Trabajo<T> trabajo;
    private final Consumer<T> alTerminar;
    private final Consumer<Exception> alFallar;

    public TareaConProgreso(JProgressBar barra, JLabel etiqueta, Trabajo<T> trabajo, Consumer<T> alTerminar, Consumer<Exception> alFallar) {
        this.barra = barra;
        this.etiqueta = etiqueta;
        this.trabajo = trabajo;
        this.alTerminar = alTerminar;
        this.alFallar = alFallar;
        addPropertyChangeListener(evento -> {
            if ("progress".equals(evento.getPropertyName())) {
                int valor = (Integer) evento.getNewValue();
                if (valor > 0) {
                    barra.setIndeterminate(false);
                    barra.setValue(valor);
                }
            }
        });
    }

    public void iniciar(String texto) {
        etiqueta.setText("  Estado: " + texto);
        barra.setValue(0);
        barra.setIndeterminate(true);
        barra.setVisible(true);
        execute();
    }
    @Override
    protected T doInBackground() throws Exception {
        return trabajo.ejecutar((porcentaje, mensaje) -> {
            if (porcentaje >= 0) {
                setProgress(Math.min(100, porcentaje));
            }
            if (mensaje != null) {
                publish(mensaje);
            }
        });
    }
    @Override
    protected void process(List<String> mensajes) {
        if (!mensajes.isEmpty()) {
            etiqueta.setText("  Estado: " + mensajes.get(mensajes.size() - 1));
        }
    }
    @Override
    protected void done() {
        barra.setVisible(false);
        barra.setIndeterminate(false);
        barra.setValue(0);
        try {
            T resultado = get();
            if (alTerminar != null) {
                alTerminar.accept(resultado);
            }
        } catch (CancellationException e) {
            etiqueta.setText("  Estado: Tarea cancelada");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (ExecutionException e) {
            Throwable causa = e.getCause();
            Exception error = causa instanceof Exception ? (Exception) causa : new Exception(causa);
            if (alFallar != null) {
                alFallar.accept(error);
            }
        }
    }
}