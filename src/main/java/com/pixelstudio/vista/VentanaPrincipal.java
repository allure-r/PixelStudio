package com.pixelstudio.vista;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.WindowConstants;

import com.pixelstudio.controlador.ControladorDisenos;
import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.controlador.ControladorProyectos;
import com.pixelstudio.controlador.ControladorPuzzle;
import com.pixelstudio.util.Constantes;

public class VentanaPrincipal extends JFrame {
    private final PanelPrincipal panelPrincipal;
    
    public VentanaPrincipal(ControladorLienzo controladorLienzo, ControladorProyectos controladorProyectos, ControladorDisenos controladorDisenos, ControladorPuzzle controladorPuzzle) {
        setTitle(Constantes.NOMBRE_APLICACION + " - Editor de Pixel Art");
        setSize(1180, 760);
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        panelPrincipal = new PanelPrincipal(controladorLienzo, controladorProyectos, controladorDisenos, controladorPuzzle);
        setContentPane(panelPrincipal);
        setJMenuBar(new BarraMenu(panelPrincipal, this::cerrar));
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
    }

    private void cerrar() {
        panelPrincipal.cerrarRecursos();
        dispose();
    }
}