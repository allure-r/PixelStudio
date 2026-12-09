package com.pixelstudio.vista.tabla;

import java.awt.Color;
import java.awt.Component;

import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import com.pixelstudio.util.Constantes;

public class RenderizadorMiniatura implements TableCellRenderer {
    private final JLabel etiqueta = new JLabel();

    public RenderizadorMiniatura() {
        etiqueta.setOpaque(true);
        etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor,
            boolean seleccionada, boolean foco, int fila, int columna) {
        if (valor instanceof ImageIcon) {
            etiqueta.setIcon((ImageIcon) valor);
            etiqueta.setText("");
        } else {
            etiqueta.setIcon(null);
            etiqueta.setText("sin vista");
            etiqueta.setForeground(Color.GRAY);
        }
        etiqueta.setBackground(seleccionada ? Constantes.MENTA : Color.WHITE);
        return etiqueta;
    }
}
