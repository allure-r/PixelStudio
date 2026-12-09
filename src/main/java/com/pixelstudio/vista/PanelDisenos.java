package com.pixelstudio.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.RowSorter;
import javax.swing.SortOrder;
import javax.swing.table.TableRowSorter;

import com.pixelstudio.controlador.ControladorDisenos;
import com.pixelstudio.controlador.ControladorProyectos;
import com.pixelstudio.excepciones.ProyectoException;
import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.util.Constantes;
import com.pixelstudio.vista.tabla.ModeloTablaDisenos;
import com.pixelstudio.vista.tabla.RenderizadorCobertura;
import com.pixelstudio.vista.tabla.RenderizadorMiniatura;

public class PanelDisenos extends JPanel {
    private final ControladorProyectos controladorProyectos;
    private final ControladorDisenos controladorDisenos;
    private final Consumer<Diseno> alAbrir;
    private final ModeloTablaDisenos modelo = new ModeloTablaDisenos();
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<Proyecto> selectorProyectos = new JComboBox<>();
    private final JLabel estado = new JLabel("  Estado: Selecciona un proyecto");
    private final JProgressBar barra = new JProgressBar();
    private boolean actualizandoCombo = false;
    private boolean ocupado = false;

    public PanelDisenos(ControladorProyectos controladorProyectos, ControladorDisenos controladorDisenos, Consumer<Diseno> alAbrir) {
        this.controladorProyectos = controladorProyectos;
        this.controladorDisenos = controladorDisenos;
        this.alAbrir = alAbrir;
        setLayout(new BorderLayout(10, 10));
        setBackground(Constantes.FONDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(crearEncabezado(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearInferior(), BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JLabel titulo = new JLabel("DISEÑOS GUARDADOS");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(Constantes.PURPURA);
        JLabel etiquetaProyecto = new JLabel("Proyecto:");
        etiquetaProyecto.setFont(new Font("Arial", Font.BOLD, 14));
        etiquetaProyecto.setForeground(Constantes.PURPURA);
        selectorProyectos.setPreferredSize(new Dimension(220, 30));
        selectorProyectos.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor,
                    int indice, boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                setText(valor instanceof Proyecto
                    ? ((Proyecto) valor).getNombre()
                    : "Selecciona un proyecto");
                return this;
            }
        });
        selectorProyectos.addActionListener(e -> {
            if (!actualizandoCombo) {
                cargarDisenos();
            }
        });
        
        JButton btnAbrir = Estilos.crearBoton("Abrir en el editor", Constantes.VIOLETA);
        JButton btnEliminar = Estilos.crearBoton("Eliminar", Constantes.PURPURA);
        JButton btnActualizar = Estilos.crearBoton("Actualizar", Constantes.MENTA);

        btnAbrir.addActionListener(e -> abrirSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnActualizar.addActionListener(e -> recargar());

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        fila.setOpaque(false);
        fila.add(etiquetaProyecto);
        fila.add(selectorProyectos);
        fila.add(btnAbrir);
        fila.add(btnEliminar);
        fila.add(btnActualizar);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(fila, BorderLayout.SOUTH);
        return encabezado;
    }

    private JScrollPane crearTabla() {
        tabla.setRowHeight(52);
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setSelectionBackground(Constantes.MENTA);
        tabla.setSelectionForeground(Constantes.PURPURA);
        tabla.setFillsViewportHeight(true);

        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabla.getTableHeader().setReorderingAllowed(false);

        tabla.getColumnModel().getColumn(ModeloTablaDisenos.COL_MINIATURA).setCellRenderer(new RenderizadorMiniatura());
        tabla.getColumnModel().getColumn(ModeloTablaDisenos.COL_COBERTURA).setCellRenderer(new RenderizadorCobertura());

        tabla.getColumnModel().getColumn(ModeloTablaDisenos.COL_MINIATURA).setMaxWidth(90);
        tabla.getColumnModel().getColumn(ModeloTablaDisenos.COL_FECHA).setPreferredWidth(150);

        TableRowSorter<ModeloTablaDisenos> ordenador = new TableRowSorter<>(modelo);
        ordenador.setSortable(ModeloTablaDisenos.COL_MINIATURA, false);
        ordenador.setSortKeys(List.of(new RowSorter.SortKey(ModeloTablaDisenos.COL_FECHA, SortOrder.DESCENDING)));
        tabla.setRowSorter(ordenador);
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirSeleccionado();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(Constantes.ROSA, 2));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    private JPanel crearInferior() {
        estado.setForeground(Constantes.PURPURA);
        barra.setVisible(false);
        barra.setPreferredSize(new Dimension(160, 18));
        JPanel inferior = new JPanel(new BorderLayout(10, 0));
        inferior.setOpaque(false);
        inferior.add(estado, BorderLayout.CENTER);
        inferior.add(barra, BorderLayout.EAST);
        return inferior;
    }

    public void recargar() {
        try {
            Proyecto anterior = (Proyecto) selectorProyectos.getSelectedItem();
            List<Proyecto> proyectos = controladorProyectos.obtenerProyectos();
            actualizandoCombo = true;
            selectorProyectos.removeAllItems();
            Proyecto elegido = null;

            for (Proyecto proyecto : proyectos) {
                selectorProyectos.addItem(proyecto);
                if (anterior != null && proyecto.getId() == anterior.getId()) {
                    elegido = proyecto;
                }
            }
            
            if (elegido != null) {
                selectorProyectos.setSelectedItem(elegido);
            } else if (selectorProyectos.getItemCount() > 0) {
                selectorProyectos.setSelectedIndex(0);
            }
            actualizandoCombo = false;
            cargarDisenos();
        } catch (ProyectoException e) {
            actualizandoCombo = false;
            mostrarError("No se pudieron consultar los proyectos", e);
        }
    }

    private void cargarDisenos() {
        Proyecto proyecto = (Proyecto) selectorProyectos.getSelectedItem();
        if (proyecto == null) {
            modelo.setDisenos(List.of());
            estado.setText("  Estado: Crea un proyecto para guardar diseños");
            return;
        }
        if (ocupado) {
            return;
        }
        ocupado = true;
        new TareaConProgreso<List<Diseno>>(
            barra, estado,
            avance -> controladorDisenos.listarPorProyecto(proyecto.getId()),
            lista -> {
                ocupado = false;
                modelo.setDisenos(lista);
                estado.setText("  Estado: " + lista.size()
                    + " diseño(s) en \"" + proyecto.getNombre() + "\"");
            },
            error -> {
                ocupado = false;
                mostrarError("No se pudieron cargar los diseños", error);
            }
        ).iniciar("Cargando diseños...");
    }

    private Diseno disenoSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Primero selecciona un diseño de la tabla.", Constantes.NOMBRE_APLICACION, JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return modelo.getDiseno(tabla.convertRowIndexToModel(fila));
    }

    private void abrirSeleccionado() {
        Diseno diseno = disenoSeleccionado();
        if (diseno != null) {
            alAbrir.accept(diseno);
        }
    }

    private void eliminarSeleccionado() {
        Diseno diseno = disenoSeleccionado();
        if (diseno == null || ocupado) {
            return;
        }

        int respuesta = JOptionPane.showConfirmDialog(
            this,
            "¿Seguro que deseas eliminar el diseño \"" + diseno.getNombre() + "\"?",
            "Confirmar eliminación",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (respuesta != JOptionPane.YES_OPTION) {
            return;
        }

        ocupado = true;
        new TareaConProgreso<Boolean>(
            barra, estado,
            avance -> controladorDisenos.eliminar(diseno.getId()),
            ok -> {
                ocupado = false;
                cargarDisenos();
            },
            error -> {
                ocupado = false;
                mostrarError("No se pudo eliminar el diseño", error);
            }
        ).iniciar("Eliminando diseño...");
    }

    private void mostrarError(String titulo, Exception e) {
        JOptionPane.showMessageDialog(this, titulo + ":\n" + e.getMessage(), Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
    }
}