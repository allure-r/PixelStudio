package com.pixelstudio.vista.tabla;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ImageIcon;
import javax.swing.table.AbstractTableModel;

import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.modelo.Lienzo;

public class ModeloTablaDisenos extends AbstractTableModel {
    public static final int COL_MINIATURA = 0;
    public static final int COL_NOMBRE = 1;
    public static final int COL_FECHA = 2;
    public static final int COL_COBERTURA = 3;

    private static final String[] COLUMNAS = {
        "Vista", "Nombre", "Creado", "Cobertura"
    };

    private static class Fila {
        final Diseno diseno;
        final ImageIcon miniatura;
        final int pixelesUsados;

        Fila(Diseno diseno, ImageIcon miniatura, int pixelesUsados) {
            this.diseno = diseno;
            this.miniatura = miniatura;
            this.pixelesUsados = pixelesUsados;
        }
    }

    private final List<Fila> filas = new ArrayList<>();

    public void setDisenos(List<Diseno> disenos) {
        filas.clear();
        for (Diseno diseno : disenos) {
            ImageIcon miniatura = null;
            int usados = -1;
            try {
                Color[][] matriz = Lienzo.matrizDesdeTexto(diseno.getDatos());
                miniatura = new ImageIcon(Lienzo.aImagen(matriz, 2, Color.WHITE));
                usados = 0;
                for (Color[] fila : matriz) {
                    for (Color color : fila) {
                        if (color != null) {
                            usados++;
                        }
                    }
                }
            } catch (DisenoException e) {
            }
            filas.add(new Fila(diseno, miniatura, usados));
        }
        fireTableDataChanged();
    }

    public Diseno getDiseno(int filaModelo) {
        return filas.get(filaModelo).diseno;
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNAS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return COLUMNAS[columna];
    }

    @Override
    public Class<?> getColumnClass(int columna) {
        switch (columna) {
            case COL_MINIATURA: return ImageIcon.class;
            case COL_COBERTURA: return Integer.class; 
            default: return String.class;
        }
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Fila datos = filas.get(fila);
        switch (columna) {
            case COL_MINIATURA: return datos.miniatura;
            case COL_NOMBRE: return datos.diseno.getNombre();
            case COL_FECHA:
                return datos.diseno.getFechaCreacion() == null
                    ? "—"
                    : datos.diseno.getFechaCreacion();
            case COL_COBERTURA: return datos.pixelesUsados;
            default: return null;
        }
    }

    @Override
    public boolean isCellEditable(int fila, int columna) {
        return false;
    }
}
