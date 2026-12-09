package com.pixelstudio.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;

public class PanelEstadisticas extends JPanel implements Observador {
    private final ControladorLienzo controlador;
    private final JLabel lblHerramienta = new JLabel();
    private final JLabel lblPixeles = new JLabel();
    private final JLabel lblColores = new JLabel();
    private final JLabel lblDominante = new JLabel();
    private final JLabel lblHistorial = new JLabel();
    private final JPanel muestraColor = new JPanel();
    private final JTextArea areaHistorial = new JTextArea();

    public PanelEstadisticas(ControladorLienzo controlador) {
        this.controlador = controlador;
        setLayout(new BorderLayout(5, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        setBackground(Color.WHITE);
        
        JPanel datos = new JPanel(new GridLayout(0, 1, 2, 4));
        datos.setOpaque(false);
        
        muestraColor.setPreferredSize(new Dimension(22, 22));
        muestraColor.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        JPanel filaDominante = new JPanel(new BorderLayout(6, 0));
        filaDominante.setOpaque(false);
        filaDominante.add(muestraColor, BorderLayout.WEST);
        filaDominante.add(lblDominante, BorderLayout.CENTER);

        datos.add(lblHerramienta);
        datos.add(lblPixeles);
        datos.add(lblColores);
        datos.add(filaDominante);
        datos.add(lblHistorial);

        areaHistorial.setEditable(false);
        areaHistorial.setFocusable(false);

        JScrollPane scroll = new JScrollPane(areaHistorial);
        scroll.setBorder(BorderFactory.createTitledBorder("Últimas acciones"));

        add(datos, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        refrescar();
    }
    @Override
    public void actualizar(EventoModelo evento) {
        refrescar();
    }

    public void refrescar() {
        int total = controlador.getFilas() * controlador.getColumnas();
        int usados = controlador.contarPixelesUsados();
        Map<Integer, Integer> histograma = controlador.histograma();
        lblHerramienta.setText("Herramienta: " + controlador.getNombreHerramienta());
        lblPixeles.setText(String.format("Píxeles pintados: %d de %d (%d%%)", usados, total, usados * 100 / total));
        lblColores.setText("Colores distintos: " + histograma.size());
        lblHistorial.setText(String.format("Deshacer: %d  |  Rehacer: %d", controlador.cantidadDeshacer(), controlador.cantidadRehacer()));

        int dominante = -1;
        int veces = 0;
        for (Map.Entry<Integer, Integer> entrada : histograma.entrySet()) {
            if (entrada.getValue() > veces) {
                veces = entrada.getValue();
                dominante = entrada.getKey();
            }
        }
        if (dominante < 0) {
            muestraColor.setBackground(Color.WHITE);
            lblDominante.setText("Color dominante: —");
        } else {
            muestraColor.setBackground(new Color(dominante));
            lblDominante.setText(String.format("Dominante: #%06X (%d px)", dominante, veces));
        }
        StringBuilder texto = new StringBuilder();
        for (String accion : controlador.historial(10)) {
            texto.append("• ").append(accion).append('\n');
        }
        areaHistorial.setText(texto.toString());
        areaHistorial.setCaretPosition(0);
    }
}