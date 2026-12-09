package com.pixelstudio.vista.tabla;

import java.awt.Color;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JProgressBar;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import com.pixelstudio.modelo.Lienzo;
import com.pixelstudio.util.Constantes;

public class RenderizadorCobertura implements TableCellRenderer {
    private final JProgressBar barra = new JProgressBar(0, 100);
    private final JLabel invalido = new JLabel("Datos dañados", SwingConstants.CENTER);

    public RenderizadorCobertura() {
        barra.setStringPainted(true);
        barra.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 6));
        barra.setForeground(Constantes.VIOLETA);

        invalido.setOpaque(true);
        invalido.setForeground(Color.RED);
    }

    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada, boolean foco, int fila, int columna) {
        int usados = valor instanceof Integer ? (Integer) valor : -1;
        if (usados < 0) {
            invalido.setBackground(seleccionada ? Constantes.MENTA : Color.WHITE);
            return invalido;
        }
        int total = Lienzo.FILAS * Lienzo.COLUMNAS;
        int porcentaje = usados * 100 / total;
        barra.setValue(porcentaje);
        barra.setString(usados + " px (" + porcentaje + "%)");
        barra.setBackground(seleccionada ? Constantes.MENTA : Color.WHITE);
        return barra;
    }
}