package com.pixelstudio.aplicacion;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.pixelstudio.controlador.ControladorDisenos;
import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.controlador.ControladorProyectos;
import com.pixelstudio.controlador.ControladorPuzzle;
import com.pixelstudio.modelo.GestorPuzzle;
import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.persistencia.InicializadorBD;
import com.pixelstudio.servicio.ServicioProyecto;
import com.pixelstudio.servicio.ServicioPuzzle;
import com.pixelstudio.util.Constantes;
import com.pixelstudio.vista.VentanaPrincipal;

public class PixelStudioApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }

            try {
                InicializadorBD.inicializar();
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                    null, e.getMessage(), Constantes.NOMBRE_APLICACION,
                    JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            ControladorLienzo controladorLienzo = new ControladorLienzo(new Lienzo());
            ControladorProyectos controladorProyectos = new ControladorProyectos(new ServicioProyecto());
            ControladorDisenos controladorDisenos = new ControladorDisenos();
            ControladorPuzzle controladorPuzzle = new ControladorPuzzle(new GestorPuzzle(), new ServicioPuzzle());
            
            new VentanaPrincipal(controladorLienzo, controladorProyectos, controladorDisenos, controladorPuzzle).setVisible(true);
        });
    }
}