package com.pixelstudio.vista;

import java.awt.Component;
import java.io.File;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public final class SelectorArchivos {
    private SelectorArchivos() {
    }

    public static File elegirImagen(Component padre) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar imagen");
        selector.setFileFilter(new FileNameExtensionFilter("Archivos de imagen (JPG, PNG, BMP, GIF)", "jpg", "jpeg", "png", "bmp", "gif"));
        return selector.showOpenDialog(padre) == JFileChooser.APPROVE_OPTION ? selector.getSelectedFile() : null;
    }

    public static File elegirDestinoPNG(Component padre) {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Exportar dibujo como PNG");
        selector.setSelectedFile(new File("pixelstudio.png"));
        selector.setFileFilter(new FileNameExtensionFilter("Imagen PNG (*.png)", "png"));
        if (selector.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File archivo = selector.getSelectedFile();
        if (!archivo.getName().toLowerCase().endsWith(".png")) {
            archivo = new File(archivo.getParentFile(), archivo.getName() + ".png");
        }
        if (archivo.exists()) {
            int respuesta = JOptionPane.showConfirmDialog(padre, "El archivo \"" + archivo.getName() + "\" ya existe.\n¿Deseas reemplazarlo?", "Confirmar reemplazo", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (respuesta != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        return archivo;
    }
}