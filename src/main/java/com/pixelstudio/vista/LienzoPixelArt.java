package com.pixelstudio.vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.JPanel;

import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;

public class LienzoPixelArt extends JPanel implements Observador {
    private static final int TAMANO_BASE = 20;
    private final ControladorLienzo controlador;
    private int ultimaFila = -1;
    private int ultimaColumna = -1;
    
    public LienzoPixelArt(ControladorLienzo controlador) {
        this.controlador = controlador;
        setPreferredSize(new Dimension(controlador.getColumnas() * TAMANO_BASE, controlador.getFilas() * TAMANO_BASE));
        setMinimumSize(new Dimension(240, 240));
        setBackground(Color.WHITE);
        MouseAdapter eventosMouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                ultimaFila = -1;
                ultimaColumna = -1;
                aplicar(e);
            }
            @Override
            public void mouseDragged(MouseEvent e) {
                if (controlador.admiteArrastre()) {
                    aplicar(e);
                }
            }
            @Override
            public void mouseReleased(MouseEvent e) {
                ultimaFila = -1;
                ultimaColumna = -1;
            }
        };
        addMouseListener(eventosMouse);
        addMouseMotionListener(eventosMouse);
        controlador.agregarObservador(this);
    }

    private int celda() {
        return Math.max(4, Math.min(getWidth() / controlador.getColumnas(), getHeight() / controlador.getFilas()));
    }

    private int origenX() {
        return (getWidth() - celda() * controlador.getColumnas()) / 2;
    }

    private int origenY() {
        return (getHeight() - celda() * controlador.getFilas()) / 2;
    }

    private void aplicar(MouseEvent e) {
        int x = e.getX() - origenX();
        int y = e.getY() - origenY();
        if (x < 0 || y < 0) {
            return;
        }
        int columna = x / celda();
        int fila = y / celda();
        if (fila >= controlador.getFilas() || columna >= controlador.getColumnas()) {
            return;
        }
        if (fila == ultimaFila && columna == ultimaColumna) {
            return;
        }
        ultimaFila = fila;
        ultimaColumna = columna;
        controlador.aplicarHerramienta(fila, columna);
    }
    @Override
    public void actualizar(EventoModelo evento) {
        switch (evento.getTipo()) {
            case PIXEL_MODIFICADO:
            case LIENZO_REEMPLAZADO:
                repaint();
                break;
            default:
                break;
        }
    }
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int tam = celda();
        int x0 = origenX();
        int y0 = origenY();
        for (int fila = 0; fila < controlador.getFilas(); fila++) {
            for (int columna = 0; columna < controlador.getColumnas(); columna++) {
                int x = x0 + columna * tam;
                int y = y0 + fila * tam;
                Color color = controlador.getColorPixel(fila, columna);
                if (color != null) {
                    g.setColor(color);
                    g.fillRect(x, y, tam, tam);
                }
                g.setColor(Color.LIGHT_GRAY);
                g.drawRect(x, y, tam, tam);
            }
        }
    }
}