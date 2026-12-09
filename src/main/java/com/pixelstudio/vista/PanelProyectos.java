package com.pixelstudio.vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;
import java.util.List;

import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.controlador.ControladorProyectos;
import com.pixelstudio.excepciones.ProyectoException;
import com.pixelstudio.util.Constantes;

public class PanelProyectos extends JPanel {
    private final ControladorProyectos servicioProyecto;
    private DefaultListModel<Proyecto> modeloLista;
    private JList<Proyecto> listaProyectos;
    private JLabel etiquetaCantidad;
    private JLabel etiquetaEstado;

    public PanelProyectos(ControladorProyectos controlador) {
        servicioProyecto = controlador;
        setLayout(new BorderLayout(15, 15));
        setBackground(Constantes.FONDO);
        setBorder(new EmptyBorder(20, 25, 20, 25));
        crearInterfaz();
        cargarProyectos();
    }

    private void crearInterfaz() {
        JPanel encabezado = new JPanel(new BorderLayout(5, 5));
        encabezado.setBackground(Constantes.FONDO);
        JLabel titulo = new JLabel("MIS PROYECTOS");
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(Constantes.PURPURA);
        JLabel subtitulo = new JLabel("Administra tus proyectos de PixelStudio.");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(Constantes.ROSA);
        JPanel textos = new JPanel(new GridLayout(2, 1, 3, 3));
        textos.setBackground(Constantes.FONDO);
        textos.add(titulo);
        textos.add(subtitulo);
        encabezado.add(textos,BorderLayout.WEST);
        etiquetaCantidad = new JLabel("Proyectos: 0");
        etiquetaCantidad.setFont(new Font("Arial", Font.BOLD, 14));
        etiquetaCantidad.setForeground(Constantes.PURPURA);
        encabezado.add(etiquetaCantidad, BorderLayout.EAST);
        modeloLista = new DefaultListModel<>();
        listaProyectos = new JList<>(modeloLista);
        listaProyectos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaProyectos.setFont(new Font("Arial", Font.PLAIN, 15));
        listaProyectos.setBackground(Color.WHITE);
        listaProyectos.setSelectionBackground(Constantes.MENTA);
        listaProyectos.setSelectionForeground(Constantes.PURPURA);
        listaProyectos.setFixedCellHeight(65);
        listaProyectos.setCellRenderer(new RenderizadorProyecto());
        JScrollPane desplazamiento = new JScrollPane(listaProyectos);
        desplazamiento.setBorder(BorderFactory.createLineBorder(Constantes.ROSA, 2));
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        panelBotones.setBackground(Constantes.FONDO);
        JButton btnNuevo = crearBoton("Nuevo proyecto", Constantes.VIOLETA);
        JButton btnEditar = crearBoton("Editar", Constantes.ROSA);
        JButton btnEliminar = crearBoton("Eliminar", Constantes.PURPURA);
        JButton btnActualizar = crearBoton("Actualizar lista", Constantes.MENTA);
        btnNuevo.addActionListener(e -> crearProyecto());
        btnEditar.addActionListener(e -> editarProyecto());
        btnEliminar.addActionListener(e -> eliminarProyecto());
        btnActualizar.addActionListener(e -> cargarProyectos());
        panelBotones.add(btnNuevo);
        panelBotones.add(btnEditar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnActualizar);
        etiquetaEstado = new JLabel("  Estado: Listo");
        etiquetaEstado.setForeground(Constantes.PURPURA);
        etiquetaEstado.setFont(new Font("Arial", Font.PLAIN, 12));
        JPanel inferior = new JPanel(new BorderLayout());
        inferior.setBackground(Constantes.FONDO);
        inferior.add(panelBotones, BorderLayout.CENTER);
        inferior.add(etiquetaEstado, BorderLayout.SOUTH);
        add(encabezado, BorderLayout.NORTH);
        add(desplazamiento, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
    }
    
    private JButton crearBoton(String texto, Color color) {
        return Estilos.crearBoton(texto, color);
    }
    
    public void cargarProyectos() {
        try {
            actualizarListaProyectos();
        } catch (ProyectoException e) {
            mostrarError(e.getMessage());
            etiquetaEstado.setText("  Estado: Error al cargar proyectos");
        }
    }

    private void actualizarListaProyectos() throws ProyectoException {
        List<Proyecto> proyectos = servicioProyecto.obtenerProyectos();
        modeloLista.clear();
        for (Proyecto proyecto : proyectos) {
            modeloLista.addElement(proyecto);
        }
        etiquetaCantidad.setText("Proyectos: " + proyectos.size());
        etiquetaEstado.setText("  Estado: Lista actualizada");
    }

    private void crearProyecto() {
        JTextField campoNombre = new JTextField(20);
        JTextArea campoDescripcion = new JTextArea(5, 20);
        campoDescripcion.setLineWrap(true);
        campoDescripcion.setWrapStyleWord(true);
        JScrollPane desplazamiento = new JScrollPane(campoDescripcion);
        JPanel formulario = new JPanel(new GridLayout(4, 1, 5, 5));
        formulario.add(new JLabel("Nombre del proyecto:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Descripción:"));
        formulario.add(desplazamiento);
        int resultado = JOptionPane.showConfirmDialog(this, formulario, "Nuevo proyecto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            servicioProyecto.crearProyecto(campoNombre.getText(), campoDescripcion.getText());
            actualizarListaProyectos();
            etiquetaEstado.setText("  Estado: Proyecto creado correctamente");
            JOptionPane.showMessageDialog(this, "El proyecto se guardó correctamente.", Constantes.NOMBRE_APLICACION, JOptionPane.INFORMATION_MESSAGE);
        } catch (ProyectoException e) {
            mostrarError(e.getMessage());
        }
    }

    private void editarProyecto() {
        Proyecto seleccionado = listaProyectos.getSelectedValue();
        if (seleccionado == null) {
            mostrarError("Selecciona un proyecto para editar.");
            return;
        }
        JTextField campoNombre = new JTextField(seleccionado.getNombre(), 20);
        JTextArea campoDescripcion = new JTextArea(seleccionado.getDescripcion(), 5, 20);
        campoDescripcion.setLineWrap(true);
        campoDescripcion.setWrapStyleWord(true);
        JScrollPane desplazamiento = new JScrollPane(campoDescripcion);
        JPanel formulario = new JPanel(new GridLayout(4, 1, 5, 5));
        formulario.add(new JLabel("Nombre del proyecto:"));
        formulario.add(campoNombre);
        formulario.add(new JLabel("Descripción:"));
        formulario.add(desplazamiento);
        int resultado = JOptionPane.showConfirmDialog(this, formulario, "Editar proyecto", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (resultado != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            servicioProyecto.actualizarProyecto(seleccionado.getId(), campoNombre.getText(), campoDescripcion.getText());
            actualizarListaProyectos();
            etiquetaEstado.setText("  Estado: Proyecto actualizado");
            JOptionPane.showMessageDialog(this, "Proyecto actualizado correctamente.", Constantes.NOMBRE_APLICACION, JOptionPane.INFORMATION_MESSAGE);

        } catch (ProyectoException e) {
            mostrarError(e.getMessage());
        }
    }

    private void eliminarProyecto() {
        Proyecto seleccionado = listaProyectos.getSelectedValue();
        if (seleccionado == null) {
            mostrarError("Selecciona un proyecto para eliminar.");
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(this, "¿Estás seguro de eliminar el proyecto \"" + seleccionado.getNombre() + "\"?\n\n" + "También se eliminarán todos los diseños asociados.", "Confirmar eliminación", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            servicioProyecto.eliminarProyecto(seleccionado.getId());
            actualizarListaProyectos();
            etiquetaEstado.setText("  Estado: Proyecto eliminado");
            JOptionPane.showMessageDialog(this, "Proyecto y diseños asociados eliminados correctamente.", Constantes.NOMBRE_APLICACION, JOptionPane.INFORMATION_MESSAGE);
        } catch (ProyectoException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
    }

    private class RenderizadorProyecto extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice, boolean seleccionado, boolean tieneFoco) {
            super.getListCellRendererComponent(lista, valor, indice, seleccionado, tieneFoco);
            if (valor instanceof Proyecto) {
                Proyecto proyecto = (Proyecto) valor;
                String descripcion =
                    proyecto.getDescripcion() == null
                    ? ""
                    : proyecto.getDescripcion();
                String fecha =
                    proyecto.getFechaCreacion() == null
                    ? ""
                    : proyecto.getFechaCreacion();
                setText("<html><b>" + proyecto.getNombre() + "</b><br>" + descripcion + "<br><small>" + fecha + "</small></html>");
            }
            setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
            return this;
        }
    }
}