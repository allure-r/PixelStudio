package com.pixelstudio.controlador;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.Map;

import com.pixelstudio.excepciones.ArchivoException;
import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.modelo.comando.CargarContenidoComando;
import com.pixelstudio.modelo.comando.Comando;
import com.pixelstudio.modelo.comando.GestorComandos;
import com.pixelstudio.modelo.comando.LimpiarLienzoComando;
import com.pixelstudio.modelo.herramienta.Herramienta;
import com.pixelstudio.modelo.herramienta.HerramientaLapiz;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;
import com.pixelstudio.servicio.ExportacionPNG;

public class ControladorLienzo {
    private final Lienzo lienzo;
    private final GestorComandos gestorComandos;
    private Herramienta herramienta;
    private Color colorActual = Color.BLACK;

    public ControladorLienzo(Lienzo lienzo) {
        if (lienzo == null) {
            throw new IllegalArgumentException("El lienzo no puede ser nulo.");
        }
        this.lienzo = lienzo;
        this.gestorComandos = new GestorComandos();
        this.herramienta = new HerramientaLapiz();
    }

    public void agregarObservador(Observador observador) {
        lienzo.agregarObservador(observador);
    }

    public void eliminarObservador(Observador observador) {
        lienzo.eliminarObservador(observador);
    }

    public int cantidadObservadores() {
        return lienzo.cantidadObservadores();
    }
    
    public int getFilas() { return lienzo.getFilas(); }

    public int getColumnas() { return lienzo.getColumnas(); }

    public Color getColorPixel(int fila, int columna) {
        return lienzo.getColorPixel(fila, columna);
    }

    public int contarPixelesUsados() { return lienzo.contarPixelesUsados(); }

    public Map<Integer, Integer> histograma() { return lienzo.histograma(); }

    public Color getColorActual() { return colorActual; }

    public String getNombreHerramienta() { return herramienta.getNombre(); }

    public boolean admiteArrastre() { return herramienta.admiteArrastre(); }

    public boolean puedeDeshacer() { return gestorComandos.puedeDeshacer(); }

    public boolean puedeRehacer() { return gestorComandos.puedeRehacer(); }

    public int cantidadDeshacer() { return gestorComandos.cantidadDeshacer(); }

    public int cantidadRehacer() { return gestorComandos.cantidadRehacer(); }

    public List<String> historial(int limite) {
        return gestorComandos.descripcionesDeshacer(limite);
    }

    public BufferedImage renderizar(int escala) {
        return lienzo.aImagen(escala, Color.WHITE);
    }

    public void usarHerramienta(Herramienta nueva) {
        if (nueva == null) {
            throw new IllegalArgumentException("La herramienta no puede ser nula.");
        }
        herramienta = nueva;
        notificar(EventoModelo.Tipo.HERRAMIENTA_CAMBIADA, "Herramienta activa: " + nueva.getNombre());
    }

    public void setColorActual(Color color) {
        if (color == null) {
            return;
        }
        colorActual = color;
        notificar(EventoModelo.Tipo.COLOR_CAMBIADO, "");
    }

    public void aplicarHerramienta(int fila, int columna) {
        Comando comando = herramienta.crearComando(
            lienzo, fila, columna, colorActual
        );
        if (comando != null) {
            ejecutar(comando);
        }
    }

    public void limpiar() {
        ejecutar(new LimpiarLienzoComando(lienzo));
    }

    public void deshacer() {
        Comando comando = gestorComandos.deshacer();
        if (comando != null) {
            notificar(EventoModelo.Tipo.HISTORIAL_MODIFICADO, "Deshacer: " + comando.descripcion());
        }
    }

    public void rehacer() {
        Comando comando = gestorComandos.rehacer();
        if (comando != null) {
            notificar(EventoModelo.Tipo.HISTORIAL_MODIFICADO, "Rehacer: " + comando.descripcion());
        }
    }

    public void cargarImagen(BufferedImage imagen) throws ArchivoException {
        ejecutar(new CargarContenidoComando(lienzo, Lienzo.matrizDesdeImagen(imagen), "imagen"));
    }

    public void cargarDatos(String datos, String nombre) throws DisenoException {
        ejecutar(new CargarContenidoComando(lienzo, Lienzo.matrizDesdeTexto(datos), "diseño \"" + nombre + "\""));
    }

    public String exportarDatos() {
        return lienzo.exportarTexto();
    }

    public ExportacionPNG prepararExportacionPNG(File destino, int escala) throws ArchivoException {
        return new ExportacionPNG(lienzo.copiarContenido(), escala, destino);
    }

    private void ejecutar(Comando comando) {
        gestorComandos.ejecutarComando(comando);
        notificar(EventoModelo.Tipo.HISTORIAL_MODIFICADO, comando.descripcion());
    }

    private void notificar(EventoModelo.Tipo tipo, String mensaje) {
        lienzo.notificarObservadores(new EventoModelo(tipo, mensaje));
    }
}