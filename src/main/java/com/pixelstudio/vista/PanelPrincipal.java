package com.pixelstudio.vista;
//revisar lo de abrir diseño
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.swing.AbstractAction;
import javax.swing.AbstractButton;
import javax.swing.Action;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTabbedPane;
import javax.swing.JToggleButton;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import java.awt.Toolkit;

import com.pixelstudio.controlador.ControladorDisenos;
import com.pixelstudio.controlador.ControladorLienzo;
import com.pixelstudio.controlador.ControladorProyectos;
import com.pixelstudio.controlador.ControladorPuzzle;
import com.pixelstudio.excepciones.ArchivoException;
import com.pixelstudio.excepciones.DisenoException;
import com.pixelstudio.excepciones.ProyectoException;
import com.pixelstudio.modelo.Diseno;
import com.pixelstudio.modelo.Proyecto;
import com.pixelstudio.modelo.herramienta.Herramienta;
import com.pixelstudio.modelo.observer.EventoModelo;
import com.pixelstudio.modelo.observer.Observador;
import com.pixelstudio.servicio.ExportacionPNG;
import com.pixelstudio.servicio.GestorImagenes;
import com.pixelstudio.util.Constantes;

public class PanelPrincipal extends JPanel {
    private static final int MENU_MASK =Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    private final ControladorLienzo controladorLienzo;
    private final ControladorProyectos controladorProyectos;
    private final ControladorDisenos controladorDisenos;
    private final GestorImagenes gestorImagenes = new GestorImagenes();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel areaCentral = new JPanel(cardLayout);
    private final JLabel estado = new JLabel("  Estado: Aplicación iniciada");
    private final JProgressBar barraProgreso = new JProgressBar(0, 100);
    private LienzoPixelArt lienzo;
    private JComboBox<Proyecto> selectorProyectos;
    private PanelCamara panelCamara;
    private PanelDisenos panelDisenos;
    private final JPanel muestraColorActivo = new JPanel();
    private final ObservadorInterfaz observadorEstado = new ObservadorInterfaz(estado);
    private final PanelVistaPrevia vistaPrevia;
    private final PanelEstadisticas estadisticas;
    private final Observador observadorAcciones = this::actualizarAcciones;
    private final Action accionNuevo;
    private final Action accionAbrirImagen;
    private final Action accionGuardar;
    private final Action accionExportar;
    private final Action accionDeshacer;
    private final Action accionRehacer;
    private final Action accionLimpiar;
    private final Map<String, List<AbstractButton>> botonesHerramienta = new HashMap<>();
    private boolean ocupado = false;

    public PanelPrincipal(ControladorLienzo controladorLienzo, ControladorProyectos controladorProyectos, ControladorDisenos controladorDisenos, ControladorPuzzle controladorPuzzle) {
        this.controladorLienzo = controladorLienzo;
        this.controladorProyectos = controladorProyectos;
        this.controladorDisenos = controladorDisenos;
        vistaPrevia = new PanelVistaPrevia(controladorLienzo);
        estadisticas = new PanelEstadisticas(controladorLienzo);
        accionNuevo = crearAccion("Nuevo lienzo", KeyEvent.VK_N, this::nuevoLienzo);
        accionAbrirImagen = crearAccion("Abrir imagen...", KeyEvent.VK_O, this::abrirImagen);
        accionGuardar = crearAccion("Guardar diseño", KeyEvent.VK_S, this::guardarDiseno);
        accionExportar = crearAccion("Exportar PNG...", KeyEvent.VK_E, this::exportarPNG);
        accionDeshacer = crearAccion("Deshacer", KeyEvent.VK_Z, controladorLienzo::deshacer);
        accionRehacer = crearAccion("Rehacer", KeyEvent.VK_Y, controladorLienzo::rehacer);
        accionLimpiar = crearAccion("Limpiar lienzo", 0, controladorLienzo::limpiar);
        setLayout(new BorderLayout());
        setBackground(Constantes.FONDO);
        areaCentral.add(crearEditor(), "EDITOR");
        panelCamara = new PanelCamara(this::recibirImagenDeCamara);
        areaCentral.add(panelCamara, "CAMARA");
        areaCentral.add(new PanelPuzzle(controladorPuzzle, () -> controladorLienzo.renderizar(20)), "PUZZLE");
        areaCentral.add(new PanelProyectos(controladorProyectos), "PROYECTOS");
        panelDisenos = new PanelDisenos(controladorProyectos, controladorDisenos, this::abrirDisenoGuardado);
        areaCentral.add(panelDisenos, "DISENOS");
        add(crearBarraSuperior(), BorderLayout.NORTH);
        add(crearMenuLateral(), BorderLayout.WEST);
        add(areaCentral, BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
        
        controladorLienzo.agregarObservador(observadorEstado);
        controladorLienzo.agregarObservador(vistaPrevia);
        controladorLienzo.agregarObservador(estadisticas);
        controladorLienzo.agregarObservador(observadorAcciones);

        actualizarAcciones(null);
        actualizarSelectorProyectos();
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Constantes.PURPURA);
        barra.setPreferredSize(new Dimension(100, 60));
        JLabel titulo = new JLabel("  PIXELSTUDIO");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(Color.WHITE);
        barra.add(titulo, BorderLayout.WEST);
        return barra;
    }

    private JPanel crearMenuLateral() {
        JPanel menu = new JPanel(new GridLayout(5, 1, 10, 10));
        menu.setBackground(Constantes.PURPURA);
        menu.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        menu.setPreferredSize(new Dimension(200, 0));
        String[][] modulos = {
            {"Editor Pixel Art", "EDITOR"},
            {"Cámara", "CAMARA"},
            {"Rompecabezas", "PUZZLE"},
            {"Mis proyectos", "PROYECTOS"},
            {"Mis diseños", "DISENOS"}
        };

        for (String[] modulo : modulos) {
            JButton boton = Estilos.crearBoton(modulo[0], Constantes.VIOLETA);
            boton.addActionListener(e -> mostrarModulo(modulo[1]));
            menu.add(boton);
        }
        return menu;
    }

    private JPanel crearBarraEstado() {
        estado.setForeground(Color.WHITE);
        estado.setFont(new Font("Arial", Font.PLAIN, 12));
        barraProgreso.setVisible(false);
        barraProgreso.setPreferredSize(new Dimension(170, 16));
        barraProgreso.setStringPainted(false);
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(Constantes.ROSA);
        panel.setPreferredSize(new Dimension(100, 30));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 10));
        panel.add(estado, BorderLayout.CENTER);
        panel.add(barraProgreso, BorderLayout.EAST);
        return panel;
    }

    private JPanel crearEditor() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Constantes.FONDO);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        JLabel titulo = new JLabel("EDITOR PIXEL ART");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(Constantes.PURPURA);
        JLabel etiquetaProyecto = new JLabel("Proyecto:");
        etiquetaProyecto.setFont(new Font("Arial", Font.BOLD, 14));
        etiquetaProyecto.setForeground(Constantes.PURPURA);
        selectorProyectos = new JComboBox<>();
        selectorProyectos.setPreferredSize(new Dimension(220, 30));
        selectorProyectos.setRenderer((lista, proyecto, indice, seleccionado, foco) -> {
            JLabel etiqueta = new JLabel(
                proyecto == null ? "Selecciona un proyecto" : proyecto.getNombre()
            );
            etiqueta.setOpaque(true);
            etiqueta.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
            etiqueta.setBackground(seleccionado ? Constantes.VIOLETA : Color.WHITE);
            etiqueta.setForeground(seleccionado ? Color.WHITE : Constantes.PURPURA);
            return etiqueta;
        });

        JPanel filaProyecto = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filaProyecto.setOpaque(false);
        filaProyecto.add(etiquetaProyecto);
        filaProyecto.add(selectorProyectos);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setOpaque(false);
        encabezado.add(titulo, BorderLayout.NORTH);
        encabezado.add(filaProyecto, BorderLayout.SOUTH);

        lienzo = new LienzoPixelArt(controladorLienzo);

        JPanel marcoLienzo = new JPanel(new BorderLayout());
        marcoLienzo.setBackground(Color.WHITE);
        marcoLienzo.setBorder(BorderFactory.createLineBorder(Constantes.ROSA, 2));
        marcoLienzo.add(lienzo, BorderLayout.CENTER);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Vista previa", vistaPrevia);
        pestanas.addTab("Estadísticas", estadisticas);
        pestanas.setPreferredSize(new Dimension(260, 0));

        JPanel inferior = new JPanel(new BorderLayout());
        inferior.setOpaque(false);
        inferior.add(crearPaleta(), BorderLayout.CENTER);
        inferior.add(crearHerramientas(), BorderLayout.SOUTH);
        panel.add(encabezado, BorderLayout.NORTH);
        panel.add(marcoLienzo, BorderLayout.CENTER);
        panel.add(pestanas, BorderLayout.EAST);
        panel.add(inferior, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel crearPaleta() {
        JPanel paleta = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        paleta.setBackground(Color.WHITE);
        paleta.setBorder(BorderFactory.createTitledBorder("Paleta de colores"));
        Color[] colores = {
            Color.BLACK, Color.WHITE, Color.RED, Color.BLUE, Color.YELLOW,
            Color.GREEN, Constantes.ROSA, Constantes.VIOLETA,
            Constantes.PURPURA, Constantes.MENTA
        };

        for (Color color : colores) {
            JButton boton = new JButton();
            boton.setPreferredSize(new Dimension(32, 32));
            boton.setBackground(color);
            boton.setOpaque(true);
            boton.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            boton.setToolTipText("Seleccionar color");
            boton.addActionListener(e -> controladorLienzo.setColorActual(color));
            paleta.add(boton);
        }

        JButton masColores = Estilos.crearBoton("Más colores...", Constantes.PURPURA);
        masColores.addActionListener(e -> {
            Color elegido = JColorChooser.showDialog(
                this, "Elegir color", controladorLienzo.getColorActual()
            );
            if (elegido != null) {
                controladorLienzo.setColorActual(elegido);
            }
        });
        paleta.add(masColores);
        JLabel activo = new JLabel("Color activo:");
        muestraColorActivo.setPreferredSize(new Dimension(32, 32));
        muestraColorActivo.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
        muestraColorActivo.setBackground(controladorLienzo.getColorActual());
        paleta.add(activo);
        paleta.add(muestraColorActivo);
        return paleta;
    }

    private JPanel crearHerramientas() {
        JPanel contenedor = new JPanel(new GridLayout(2, 1, 5, 5));
        contenedor.setOpaque(false);

        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        fila1.setOpaque(false);
        ButtonGroup grupo = new ButtonGroup();

        for (Herramienta herramienta : CatalogoHerramientas.todas()) {
            JToggleButton boton = new JToggleButton(herramienta.getNombre());
            boton.setFocusPainted(false);
            boton.setFont(new Font("Arial", Font.BOLD, 13));
            boton.addActionListener(e -> seleccionarHerramienta(herramienta));
            grupo.add(boton);
            registrarBotonHerramienta(herramienta.getNombre(), boton);
            fila1.add(boton);
            if (herramienta.getNombre().equals(controladorLienzo.getNombreHerramienta())) {
                boton.setSelected(true);
            }
        }

        fila1.add(botonAccion(accionDeshacer));
        fila1.add(botonAccion(accionRehacer));
        fila1.add(botonAccion(accionLimpiar));

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        fila2.setOpaque(false);

        JButton abrirDiseno = Estilos.crearBoton("Abrir diseño", Constantes.PURPURA);
        abrirDiseno.addActionListener(e -> mostrarModulo("DISENOS"));
        fila2.add(botonAccion(accionGuardar));
        fila2.add(abrirDiseno);
        fila2.add(botonAccion(accionAbrirImagen));
        fila2.add(botonAccion(accionExportar));

        contenedor.add(fila1);
        contenedor.add(fila2);
        return contenedor;
    }

    private JButton botonAccion(Action accion) {
        JButton boton = Estilos.crearBoton((String) accion.getValue(Action.NAME), Constantes.VIOLETA);
        boton.addActionListener(accion);
        
        accion.addPropertyChangeListener(e -> {
            if ("enabled".equals(e.getPropertyName())) {
                boton.setEnabled(accion.isEnabled());
                boton.setBackground(accion.isEnabled() ? Constantes.VIOLETA : Color.LIGHT_GRAY);
            }
        });
        return boton;
    }

    private Action crearAccion(String nombre, int tecla, Runnable cuerpo) {
        AbstractAction accion = new AbstractAction(nombre) {
            @Override
            public void actionPerformed(ActionEvent e) {
                cuerpo.run();
            }
        };
        if (tecla != 0) {
            accion.putValue(Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(tecla, MENU_MASK));
        }
        return accion;
    }

    public Action getAccionNuevo() { return accionNuevo; }
    public Action getAccionAbrirImagen() { return accionAbrirImagen; }
    public Action getAccionGuardar() { return accionGuardar; }
    public Action getAccionExportar() { return accionExportar; }
    public Action getAccionDeshacer() { return accionDeshacer; }
    public Action getAccionRehacer() { return accionRehacer; }
    public Action getAccionLimpiar() { return accionLimpiar; }

    public void registrarBotonHerramienta(String nombre, AbstractButton boton) {
        botonesHerramienta.computeIfAbsent(nombre, k -> new ArrayList<>()).add(boton);
    }

    public String getNombreHerramientaActiva() {
        return controladorLienzo.getNombreHerramienta();
    }

    public void seleccionarHerramienta(Herramienta herramienta) {
        controladorLienzo.usarHerramienta(herramienta);
    }

    public void setVistaPreviaEnVivo(boolean activa) {
        if (activa) {
            controladorLienzo.agregarObservador(vistaPrevia);
            vistaPrevia.repaint();
        } else {
            controladorLienzo.eliminarObservador(vistaPrevia);
        }
        mostrarMensaje(activa ? "Vista previa en vivo activada (observador agregado)" : "Vista previa en vivo desactivada (observador eliminado)");
    }

    public void setEstadisticasEnVivo(boolean activas) {
        if (activas) {
            controladorLienzo.agregarObservador(estadisticas);
            estadisticas.refrescar();
        } else {
            controladorLienzo.eliminarObservador(estadisticas);
        }
        mostrarMensaje(activas ? "Estadísticas en vivo activadas (observador agregado)" : "Estadísticas en vivo desactivadas (observador eliminado)");
    }

    public void acercaDe() {
        JOptionPane.showMessageDialog(this,
            Constantes.NOMBRE_APLICACION + " " + Constantes.VERSION + "\nEditor de pixel art con cámara y rompecabezas.\n\n" + "Patrones: Observer, Strategy y Command.\n" + "Arquitectura: MVC · Java Swing · SQLite.", "Acerca de", JOptionPane.INFORMATION_MESSAGE);
    }

    private void nuevoLienzo() {
        int respuesta = JOptionPane.showConfirmDialog(this, "Se limpiará el lienzo (podrás deshacerlo). ¿Continuar?", "Nuevo lienzo", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            controladorLienzo.limpiar();
        }
    }

    private void guardarDiseno() {
        Proyecto proyecto = (Proyecto) selectorProyectos.getSelectedItem();
        if (proyecto == null) {
            JOptionPane.showMessageDialog(this, "Primero debes crear y seleccionar un proyecto.", "Proyecto no seleccionado", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String nombre = JOptionPane.showInputDialog(this, "Ingresa el nombre del diseño:", proyecto.getNombre());
        if (nombre == null) {
            return;
        }
        if (nombre.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debes ingresar un nombre para el diseño.", "Nombre inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String datos = controladorLienzo.exportarDatos();
        ejecutarTarea(
            "Guardando diseño...",
            avance -> controladorDisenos.guardar(proyecto.getId(), nombre, datos),
            ok -> mostrarMensaje("Diseño \"" + nombre.trim() + "\" guardado correctamente"),
            "No se pudo guardar el diseño"
        );
    }

    private void abrirImagen() {
        File archivo = SelectorArchivos.elegirImagen(this);
        if (archivo == null) {
            return;
        }
        ejecutarTarea(
            "Leyendo imagen...",
            avance -> gestorImagenes.cargarImagen(archivo),
            imagen -> {
                try {
                    controladorLienzo.cargarImagen(imagen);
                } catch (ArchivoException e) {
                    mostrarError("No se pudo cargar la imagen en el editor", e);
                }
            },
            "No se pudo abrir la imagen"
        );
    }

    private void exportarPNG() {
        String[] opciones = {
            "24 × 24 px (tamaño real)", "240 × 240 px", "480 × 480 px", "768 × 768 px"
        };
        int[] escalas = {1, 10, 20, 32};
        int eleccion = JOptionPane.showOptionDialog(this, "Tamaño de la imagen exportada:", "Exportar PNG", JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[2]);

        if (eleccion < 0) {
            return;
        }
        File destino = SelectorArchivos.elegirDestinoPNG(this);
        if (destino == null) {
            return;
        }
        try {
            ExportacionPNG exportacion = controladorLienzo.prepararExportacionPNG(destino, escalas[eleccion]);
            ejecutarTarea(
                "Exportando PNG...",
                avance -> exportacion.ejecutar(
                    p -> avance.reportar(p, "Exportando PNG... " + p + "%")
                ),
                archivo -> mostrarMensaje("Imagen exportada: " + archivo.getName()),
                "No se pudo exportar la imagen"
            );
        } catch (ArchivoException e) {
            mostrarError("No se pudo exportar la imagen", e);
        }
    }

    private void abrirDisenoGuardado(Diseno diseno) {
        try {
            controladorLienzo.cargarDatos(diseno.getDatos(), diseno.getNombre());
            mostrarModulo("EDITOR");
            mostrarMensaje("Diseño abierto: " + diseno.getNombre());
        } catch (DisenoException e) {
            mostrarError("No se pudo abrir el diseño", e);
        }
    }

    private void recibirImagenDeCamara(BufferedImage imagen) {
        if (imagen == null) {
            return;
        }
        try {
            controladorLienzo.cargarImagen(imagen);
            mostrarModulo("EDITOR");
            mostrarMensaje("Imagen recibida desde la cámara");
        } catch (ArchivoException e) {
            mostrarError("No se pudo cargar la imagen en el editor", e);
        }
    }

    private <T> void ejecutarTarea(String texto, TareaConProgreso.Trabajo<T> trabajo, Consumer<T> alTerminar, String mensajeError) {
        if (ocupado) {
            mostrarMensaje("Espera: hay otra tarea en curso");
            return;
        }
        ocupado = true;

        new TareaConProgreso<T>(
            barraProgreso, estado, trabajo,
            resultado -> {
                ocupado = false;
                alTerminar.accept(resultado);
            },
            error -> {
                ocupado = false;
                mostrarError(mensajeError, error);
            }
        ).iniciar(texto);
    }

    private static final Map<String, String> TEXTO_MODULO = Map.of(
        "EDITOR", "Editor Pixel Art",
        "CAMARA", "Módulo de cámara",
        "PUZZLE", "Módulo de rompecabezas",
        "PROYECTOS", "Administración de proyectos",
        "DISENOS", "Diseños guardados"
    );

    public void mostrarModulo(String modulo) {
        cardLayout.show(areaCentral, modulo);
        if (!"CAMARA".equals(modulo)) {
            panelCamara.detenerTransmision();
        }
        if ("EDITOR".equals(modulo)) {
            actualizarSelectorProyectos();
        }
        if ("DISENOS".equals(modulo)) {
            panelDisenos.recargar();
        }
        mostrarMensaje(TEXTO_MODULO.getOrDefault(modulo, "Aplicación iniciada"));
    }

    private void actualizarAcciones(EventoModelo evento) {
        Runnable cambio = () -> {
            accionDeshacer.setEnabled(controladorLienzo.puedeDeshacer());
            accionRehacer.setEnabled(controladorLienzo.puedeRehacer());
            muestraColorActivo.setBackground(controladorLienzo.getColorActual());
            List<AbstractButton> botones = botonesHerramienta.get(controladorLienzo.getNombreHerramienta());

            if (botones != null) {
                botones.forEach(b -> b.setSelected(true));
            }
        };

        if (SwingUtilities.isEventDispatchThread()) {
            cambio.run();
        } else {
            SwingUtilities.invokeLater(cambio);
        }
    }

    private void actualizarSelectorProyectos() {
        if (selectorProyectos == null) {
            return;
        }
        try {
            Proyecto anterior = (Proyecto) selectorProyectos.getSelectedItem();
            List<Proyecto> proyectos = controladorProyectos.obtenerProyectos();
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
        } catch (ProyectoException e) {
            mostrarError("No se pudieron actualizar los proyectos", e);
        }
    }

    private void mostrarMensaje(String texto) {
        estado.setText("  Estado: " + texto);
    }

    private void mostrarError(String titulo, Exception e) {
        JOptionPane.showMessageDialog(this, titulo + ":\n" + e.getMessage(), Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
        mostrarMensaje(titulo);
    }

    public void cerrarRecursos() {
        panelCamara.cerrarRecursos();
    }
}