package com.pixelstudio.vista;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;

public class PanelVistaPrevia extends JPanel implements Observador {
    private static final int ESCALA = 4;
    private final ControladorLienzo controlador;

    public PanelVistaPrevia(ControladorLienzo controlador) {
        this.controlador = controlador;
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createTitledBorder("Vista previa (1:4)"));
        int borde = 40;
        setPreferredSize(new Dimension(controlador.getColumnas() * ESCALA + borde, controlador.getFilas() * ESCALA + borde));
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
        int ancho = controlador.getColumnas() * ESCALA;
        int alto = controlador.getFilas() * ESCALA;
        int x0 = (getWidth() - ancho) / 2;
        int y0 = (getHeight() - alto) / 2 + 8;
        g.setColor(new Color(0xF2F2F2));
        g.fillRect(x0, y0, ancho, alto);
        for (int fila = 0; fila < controlador.getFilas(); fila++) {
            for (int columna = 0; columna < controlador.getColumnas(); columna++) {
                Color color = controlador.getColorPixel(fila, columna);
                if (color != null) {
                    g.setColor(color);
                    g.fillRect(x0 + columna * ESCALA, y0 + fila * ESCALA, ESCALA, ESCALA);
                }
            }
        }
        g.setColor(Color.GRAY);
        g.drawRect(x0 - 1, y0 - 1, ancho + 1, alto + 1);
    }
}