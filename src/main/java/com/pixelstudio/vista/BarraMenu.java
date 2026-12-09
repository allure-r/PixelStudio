package com.pixelstudio.vista;

import java.awt.Toolkit;
import java.awt.event.KeyEvent;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;
import javax.swing.KeyStroke;

import com.pixelstudio.modelo.herramienta.Herramienta;

public class BarraMenu extends JMenuBar {
    private static final int MASK = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();

    public BarraMenu(PanelPrincipal panel, Runnable salir) {
        add(crearMenuArchivo(panel, salir));
        add(crearMenuEditar(panel));
        add(crearMenuHerramientas(panel));
        add(crearMenuVer(panel));
        add(crearMenuModulos(panel));
        add(crearMenuAyuda(panel));
    }

    private JMenu crearMenuArchivo(PanelPrincipal panel, Runnable salir) {
        JMenu menu = new JMenu("Archivo");
        menu.setMnemonic(KeyEvent.VK_A);
        menu.add(new JMenuItem(panel.getAccionNuevo()));
        menu.add(new JMenuItem(panel.getAccionAbrirImagen()));
        menu.add(new JMenuItem(panel.getAccionGuardar()));
        menu.add(new JMenuItem(panel.getAccionExportar()));
        menu.addSeparator();
        JMenuItem itemSalir = new JMenuItem("Salir");
        itemSalir.setAccelerator(KeyStroke.getKeyStroke(KeyEvent.VK_Q, MASK));
        itemSalir.addActionListener(e -> salir.run());
        menu.add(itemSalir);
        return menu;
    }

    private JMenu crearMenuEditar(PanelPrincipal panel) {
        JMenu menu = new JMenu("Editar");
        menu.setMnemonic(KeyEvent.VK_E);
        menu.add(new JMenuItem(panel.getAccionDeshacer()));
        menu.add(new JMenuItem(panel.getAccionRehacer()));
        menu.addSeparator();
        menu.add(new JMenuItem(panel.getAccionLimpiar()));
        return menu;
    }

    private JMenu crearMenuHerramientas(PanelPrincipal panel) {
        JMenu menu = new JMenu("Herramientas");
        menu.setMnemonic(KeyEvent.VK_H);
        ButtonGroup grupo = new ButtonGroup();
        int[] teclas = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3};
        int i = 0;
        for (Herramienta herramienta : CatalogoHerramientas.todas()) {
            JRadioButtonMenuItem item = new JRadioButtonMenuItem(herramienta.getNombre());
            if (i < teclas.length) {
                item.setAccelerator(KeyStroke.getKeyStroke(teclas[i], MASK));
            }
            item.setSelected(herramienta.getNombre().equals(panel.getNombreHerramientaActiva()));
            item.addActionListener(e -> panel.seleccionarHerramienta(herramienta));
            grupo.add(item);
            panel.registrarBotonHerramienta(herramienta.getNombre(), item);
            menu.add(item);
            i++;
        }
        return menu;
    }

    private JMenu crearMenuVer(PanelPrincipal panel) {
        JMenu menu = new JMenu("Ver");
        menu.setMnemonic(KeyEvent.VK_V);
        JCheckBoxMenuItem previa = new JCheckBoxMenuItem("Vista previa en vivo", true);
        previa.addActionListener(e -> panel.setVistaPreviaEnVivo(previa.isSelected()));
        JCheckBoxMenuItem estadisticas = new JCheckBoxMenuItem("Estadísticas en vivo", true);
        estadisticas.addActionListener(e -> panel.setEstadisticasEnVivo(estadisticas.isSelected()));
        menu.add(previa);
        menu.add(estadisticas);
        return menu;
    }

    private JMenu crearMenuModulos(PanelPrincipal panel) {
        JMenu menu = new JMenu("Módulos");
        menu.setMnemonic(KeyEvent.VK_M);
        String[][] modulos = {
            {"Editor Pixel Art", "EDITOR"}, {"Cámara", "CAMARA"},
            {"Rompecabezas", "PUZZLE"}, {"Mis proyectos", "PROYECTOS"},
            {"Mis diseños", "DISENOS"}
        };
        int tecla = KeyEvent.VK_F1;
        for (String[] modulo : modulos) {
            JMenuItem item = new JMenuItem(modulo[0]);
            item.setAccelerator(KeyStroke.getKeyStroke(tecla++, 0));
            item.addActionListener(e -> panel.mostrarModulo(modulo[1]));
            menu.add(item);
        }
        return menu;
    }

    private JMenu crearMenuAyuda(PanelPrincipal panel) {
        JMenu menu = new JMenu("Ayuda");
        JMenuItem acerca = new JMenuItem("Acerca de PixelStudio");
        acerca.addActionListener(e -> panel.acercaDe());
        menu.add(acerca);
        return menu;
    }
}