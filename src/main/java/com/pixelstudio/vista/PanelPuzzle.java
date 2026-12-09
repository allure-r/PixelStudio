package com.pixelstudio.vista;

import javax.swing.*;

import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Transferable;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.function.Supplier;
import java.util.concurrent.ExecutionException;
import javax.swing.table.DefaultTableModel;

import com.pixelstudio.modelo.GestorPuzzle;
import com.pixelstudio.modelo.PiezaPuzzle;
import com.pixelstudio.controlador.ControladorPuzzle;
import com.pixelstudio.servicio.GestorImagenes;
import com.pixelstudio.modelo.ResultadoPuzzle;
import com.pixelstudio.util.Constantes;

public class PanelPuzzle extends JPanel {
    private final Color FONDO = Constantes.FONDO;
    private final Color ROSA = Constantes.ROSA;
    private final Color VIOLETA = Constantes.VIOLETA;
    private final Color PURPURA = Constantes.PURPURA;
    private final Color MENTA = Constantes.MENTA;
    private GestorPuzzle gestorPuzzle;
    private ControladorPuzzle controladorPuzzle;
    private GestorImagenes gestorImagenes;
    private final Supplier<BufferedImage> proveedorImagenEditor;
    private JPanel panelPiezas;
    private JLabel etiquetaEstado;
    private JLabel etiquetaImagen;
    private JLabel etiquetaMovimientos;
    private JLabel etiquetaTiempo;
    private JComboBox<String> selectorDificultad;
    private int primeraSeleccion = -1;
    private Timer cronometro;
    private int movimientos = 0;
    private int segundos = 0;
    private boolean puzzleIniciado = false;
    private boolean puzzleTerminado = false;

    public PanelPuzzle(ControladorPuzzle controladorPuzzle, Supplier<BufferedImage> proveedorImagenEditor) {
        this.controladorPuzzle = controladorPuzzle;
        this.gestorPuzzle = controladorPuzzle.getGestorPuzzle();
        this.proveedorImagenEditor = proveedorImagenEditor;
        gestorImagenes = new GestorImagenes();
        setLayout(new BorderLayout(10, 10));
        setBackground(FONDO);
        crearInterfaz();
        cronometro = new Timer(1000, e -> actualizarCronometro());
    }
    
    private void crearInterfaz() {
        JPanel panelSuperior = new JPanel(new BorderLayout(5, 10));
        panelSuperior.setBackground(FONDO);
        panelSuperior.setBorder(BorderFactory.createEmptyBorder(15, 10, 5, 10));
        JLabel titulo = new JLabel("ROMPECABEZAS", SwingConstants.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 25));
        titulo.setForeground(PURPURA);
        panelSuperior.add(titulo, BorderLayout.NORTH);
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        controles.setBackground(FONDO);
        JButton btnCargar = crearBoton("Cargar imagen");
        JButton btnEditor = crearBoton("Imagen del editor");
        JButton btnMejores = crearBoton("Mejores tiempos");
        JButton btnVerOriginal = crearBoton("Ver original");
        JButton btnMezclar = crearBoton("Mezclar");
        JButton btnReiniciar = crearBoton("Reiniciar");
        selectorDificultad = new JComboBox<>(new String[] {"Fácil (3x3)", "Medio (4x4)", "Difícil (5x5)"});
        selectorDificultad.setFont(new Font("Arial", Font.PLAIN, 13));
        btnCargar.addActionListener(e -> cargarImagen());
        btnEditor.addActionListener(e -> usarImagenDelEditor());
        btnMejores.addActionListener(e -> mostrarMejoresTiempos());
        btnVerOriginal.addActionListener(e -> mostrarImagenOriginal());
        btnMezclar.addActionListener(e -> mezclarPuzzle());
        btnReiniciar.addActionListener(e -> reiniciarPuzzle());
        controles.add(btnCargar);
        controles.add(btnEditor);
        controles.add(btnVerOriginal);
        controles.add(new JLabel("Dificultad:"));
        controles.add(selectorDificultad);
        controles.add(btnMezclar);
        controles.add(btnReiniciar);
        controles.add(btnMejores);
        panelSuperior.add(controles, BorderLayout.CENTER);
        panelPiezas = new JPanel();
        panelPiezas.setBackground(Color.WHITE);
        panelPiezas.setBorder(BorderFactory.createLineBorder(ROSA, 2));
        panelPiezas.setPreferredSize(new Dimension(500, 400));
        etiquetaImagen = new JLabel("Selecciona una imagen para comenzar.", SwingConstants.CENTER);
        etiquetaEstado = new JLabel("Estado: Esperando imagen", SwingConstants.CENTER);
        etiquetaEstado.setForeground(PURPURA);
        etiquetaEstado.setFont(new Font("Arial", Font.BOLD, 13));
        etiquetaMovimientos = new JLabel("Movimientos: 0", SwingConstants.CENTER);
        etiquetaTiempo = new JLabel("Tiempo: 00:00", SwingConstants.CENTER);
        etiquetaMovimientos.setFont( new Font("Arial", Font.BOLD, 14));
        etiquetaTiempo.setFont(new Font("Arial", Font.BOLD, 14));
        etiquetaMovimientos.setForeground(PURPURA);
        etiquetaTiempo.setForeground(PURPURA);
        JPanel panelEstadisticas = new JPanel(new GridLayout(1, 2, 10, 5));
        panelEstadisticas.setBackground(FONDO);
        panelEstadisticas.add(etiquetaMovimientos);
        panelEstadisticas.add(etiquetaTiempo);
        JPanel inferior = new JPanel(new GridLayout(3, 1, 5, 5));
        inferior.setBackground(FONDO);
        inferior.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        inferior.add(etiquetaImagen);
        inferior.add(panelEstadisticas);
        inferior.add(etiquetaEstado);
        add(panelSuperior, BorderLayout.NORTH);
        add(panelPiezas, BorderLayout.CENTER);
        add(inferior, BorderLayout.SOUTH);
    }

    private JButton crearBoton(String texto) {
        return Estilos.crearBoton(texto, VIOLETA);
    }

    private void cargarImagen() {
        File archivo = SelectorArchivos.elegirImagen(this);
        if (archivo == null) {
            return;
        }
        try {
            prepararConImagen(gestorImagenes.cargarImagen(archivo));
            etiquetaImagen.setText("Imagen cargada correctamente.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar imagen", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void usarImagenDelEditor() {
        BufferedImage imagen = proveedorImagenEditor.get();
        gestorImagenes.establecerImagen(imagen);
        prepararConImagen(imagen);
        etiquetaImagen.setText("Dibujo del editor cargado.");
    }

    private void prepararConImagen(BufferedImage imagen) {
        detenerCronometro();
        reiniciarEstadisticas();
        puzzleIniciado = false;
        puzzleTerminado = false;
        int filas = obtenerDificultad();
        gestorPuzzle.dividirImagen(imagen, filas, filas);
        primeraSeleccion = -1;
        mostrarPiezas();
        etiquetaEstado.setText("Estado: Rompecabezas preparado. Presiona Mezclar.");
    }
    
    private int obtenerDificultad() {
        int seleccion = selectorDificultad.getSelectedIndex();
        return seleccion + 3;
    }
    
    private void mezclarPuzzle() {
        if (gestorPuzzle.getCantidadPiezas() == 0) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar una imagen.");
            return;
        }
        detenerCronometro();
        reiniciarEstadisticas();
        gestorPuzzle.mezclarPiezas();
        primeraSeleccion = -1;
        puzzleIniciado = true;
        puzzleTerminado = false;
        mostrarPiezas();
        cronometro.start();
        etiquetaEstado.setText("Estado: Rompecabezas en juego");
    }

    private void reiniciarPuzzle() {
        BufferedImage imagen = gestorImagenes.getImagenActual();
        if (imagen == null) {
            JOptionPane.showMessageDialog(this, "No hay ninguna imagen cargada.");
            return;
        }
        detenerCronometro();
        reiniciarEstadisticas();
        puzzleIniciado = false;
        puzzleTerminado = false;
        int filas = obtenerDificultad();
        gestorPuzzle.dividirImagen(imagen, filas, filas);
        primeraSeleccion = -1;
        mostrarPiezas();
        etiquetaEstado.setText("Estado: Puzzle reiniciado. Presiona Mezclar.");
    }

    private void reiniciarEstadisticas() {
        movimientos = 0;
        segundos = 0;
        actualizarEtiquetaMovimientos();
        actualizarEtiquetaTiempo();
    }

    private void registrarMovimiento() {
        movimientos++;
        actualizarEtiquetaMovimientos();
    }

    private void actualizarEtiquetaMovimientos() {
        etiquetaMovimientos.setText("Movimientos: " + movimientos);
    }

    private void actualizarCronometro() {
        if (!puzzleIniciado || puzzleTerminado) {
            return;
        }
        segundos++;
        actualizarEtiquetaTiempo();
    }

    private void actualizarEtiquetaTiempo() {
        int horas = segundos / 3600;
        int minutos = (segundos % 3600) / 60;
        int segundosRestantes = segundos % 60;
        String tiempo;
        if (horas > 0) {
            tiempo = String.format("%02d:%02d:%02d", horas, minutos, segundosRestantes);
        } else {
            tiempo = String.format("%02d:%02d", minutos, segundosRestantes);
        }
        etiquetaTiempo.setText("Tiempo: " + tiempo);
    }

    private void detenerCronometro() {
        if (cronometro != null) {
            cronometro.stop();
        }
    }

    private void mostrarPiezas() {
        panelPiezas.removeAll();
        int filas = gestorPuzzle.getFilas();
        int columnas = gestorPuzzle.getColumnas();
        panelPiezas.setLayout(new GridLayout(filas, columnas, 3, 3));
        List<PiezaPuzzle> piezas = gestorPuzzle.getPiezas();
        PiezaPuzzle[][] tablero = new PiezaPuzzle[filas][columnas];
        
        for (PiezaPuzzle pieza : piezas) {
            tablero[pieza.getFilaActual()][pieza.getColumnaActual()] = pieza;
        }
        for (int fila = 0; fila < filas; fila++) {
            for (int columna = 0; columna < columnas; columna++) {
                PiezaPuzzle pieza = tablero[fila][columna];
                JLabel etiqueta = new JLabel();
                if (pieza != null) {
                    etiqueta.setIcon(new ImageIcon(pieza.getImagen()));
                    int indice = piezas.indexOf(pieza);
                    if (pieza.estaEnPosicionCorrecta()) {
                        etiqueta.setBorder(BorderFactory.createLineBorder(MENTA, 4));
                        etiqueta.setToolTipText("¡Pieza colocada correctamente!");
                    } else {
                        etiqueta.setBorder(BorderFactory.createLineBorder(PURPURA, 2));
                        etiqueta.setToolTipText("Puedes mover esta pieza.");
                        etiqueta.setTransferHandler(crearTransferencia(indice));
                        etiqueta.addMouseListener(
                            new MouseAdapter() {
                                @Override
                                public void mousePressed(MouseEvent e) {
                                    if (!puzzleIniciado || puzzleTerminado) {
                                        return;
                                    }
                                    JComponent componente = (JComponent) e.getSource();
                                    TransferHandler manejador = componente.getTransferHandler();
                                    if (manejador != null) {
                                        manejador.exportAsDrag(componente, e, TransferHandler.MOVE);
                                    }
                                }
                                @Override
                                public void mouseClicked(MouseEvent e) {
                                    seleccionarPieza(indice);
                                }
                            }
                        );
                    }
                }
                etiqueta.setHorizontalAlignment(SwingConstants.CENTER);
                etiqueta.setOpaque(true);
                etiqueta.setBackground(Color.WHITE);
                panelPiezas.add(etiqueta);
            }
        }
        panelPiezas.revalidate();
        panelPiezas.repaint();
    }

    private TransferHandler crearTransferencia(int indiceDestino) {
        return new TransferHandler() {
            @Override
            protected Transferable createTransferable(JComponent componente) {
                return new StringSelection(String.valueOf(indiceDestino));
            }
            @Override
            public int getSourceActions(JComponent componente) {
                return MOVE;
            }
            @Override
            public boolean canImport(TransferSupport soporte) {
                return soporte.isDataFlavorSupported(DataFlavor.stringFlavor);
            }
            @Override
            public boolean importData(TransferSupport soporte) {
                if (!canImport(soporte)) {
                    return false;
                }
                if (!puzzleIniciado || puzzleTerminado) {
                    return false;
                }
                try {
                    int indiceOrigen = Integer.parseInt((String) soporte.getTransferable().getTransferData(DataFlavor.stringFlavor));
                    if (indiceOrigen == indiceDestino) {
                        return false;
                    }
                    List<PiezaPuzzle> piezas = gestorPuzzle.getPiezas();

                    if (indiceOrigen < 0 || indiceOrigen >= piezas.size() || indiceDestino < 0 || indiceDestino >= piezas.size()) {
                        return false;
                    }
                    PiezaPuzzle piezaOrigen = piezas.get(indiceOrigen);
                    PiezaPuzzle piezaDestino = piezas.get(indiceDestino);

                    if (piezaOrigen.estaEnPosicionCorrecta() || piezaDestino.estaEnPosicionCorrecta()) {
                        return false;
                    }
                    controladorPuzzle.intercambiarPiezas(indiceOrigen,indiceDestino);
                    registrarMovimiento();
                    primeraSeleccion = -1;
                    mostrarPiezas();
                    comprobarVictoria();
                    return true;
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(PanelPuzzle.this, "No se pudo mover la pieza: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        };
    }

    private void seleccionarPieza(int indice) {
        if (!puzzleIniciado || puzzleTerminado) {
            return;
        }
        List<PiezaPuzzle> piezas = gestorPuzzle.getPiezas();
        if (indice < 0 || indice >= piezas.size()) {
            return;
        }

        if (piezas.get(indice).estaEnPosicionCorrecta()) {
            return;
        }

        if (primeraSeleccion == -1) {
            primeraSeleccion = indice;
            etiquetaEstado.setText("Estado: Selecciona otra pieza.");
            return;
        }
        if (primeraSeleccion == indice) {
            primeraSeleccion = -1;
            etiquetaEstado.setText("Estado: Selección cancelada.");
            return;
        }
        
        if (primeraSeleccion >= piezas.size() || piezas.get(primeraSeleccion).estaEnPosicionCorrecta()) {
            primeraSeleccion = -1;
            return;
        }
        controladorPuzzle.intercambiarPiezas(primeraSeleccion, indice);
        registrarMovimiento();
        primeraSeleccion = -1;
        mostrarPiezas();
        comprobarVictoria();
    }

    private void mostrarImagenOriginal() {
        BufferedImage imagen = gestorImagenes.getImagenActual();
        if (imagen == null) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar una imagen.", "Imagen no disponible", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int anchoMaximo = 600;
        int altoMaximo = 450;
        double escala = Math.min((double) anchoMaximo / imagen.getWidth(),(double) altoMaximo / imagen.getHeight());
        int nuevoAncho = Math.max(1, (int) (imagen.getWidth() * escala));
        int nuevoAlto = Math.max(1, (int) (imagen.getHeight() * escala));
        Image imagenEscalada = imagen.getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH);
        JLabel etiqueta = new JLabel(new ImageIcon(imagenEscalada));
        JOptionPane.showMessageDialog(this, etiqueta, "Imagen original", JOptionPane.PLAIN_MESSAGE);
    }

    private void comprobarVictoria() {
        if (controladorPuzzle.comprobarVictoria()) {
            puzzleTerminado = true;
            detenerCronometro();
            etiquetaEstado.setText("¡Felicidades! Rompecabezas completado.");
            guardarResultado();
            JOptionPane.showMessageDialog(
                this, "¡Has completado el rompecabezas!\n\n" + "Movimientos: " + movimientos + "\nTiempo: " + etiquetaTiempo.getText().replace("Tiempo: ", ""), "¡Victoria!", JOptionPane.INFORMATION_MESSAGE);
        } else {
            etiquetaEstado.setText("Estado: Continúa resolviendo el rompecabezas.");
        }
    }

    private void guardarResultado() {
        final int totalMovimientos = movimientos;
        final int totalSegundos = segundos;
        final String dificultad = String.valueOf(selectorDificultad.getSelectedItem());
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                controladorPuzzle.registrarVictoria(
                    totalMovimientos, totalSegundos, dificultad
                );
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    etiquetaEstado.setText("¡Felicidades! Resultado guardado en Mejores tiempos.");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    etiquetaEstado.setText("No se pudo guardar el resultado: " + e.getCause().getMessage());
                }
            }
        }.execute();
    }

    private void mostrarMejoresTiempos() {
        new SwingWorker<List<ResultadoPuzzle>, Void>() {
            @Override
            protected List<ResultadoPuzzle> doInBackground() throws Exception {
                return controladorPuzzle.mejoresResultados(10);
            }
            @Override
            protected void done() {
                try {
                    List<ResultadoPuzzle> lista = get();
                    if (lista.isEmpty()) {
                        JOptionPane.showMessageDialog(PanelPuzzle.this, "Todavía no hay partidas completadas.", "Mejores tiempos", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    DefaultTableModel modelo = new DefaultTableModel(
                        new String[] {
                            "Dificultad", "Movimientos", "Tiempo (s)", "Fecha"
                        }, 0
                    ) {
                        @Override
                        public boolean isCellEditable(int f, int c) {
                            return false;
                        }
                    };

                    for (ResultadoPuzzle r : lista) {
                        modelo.addRow(new Object[] {
                            r.getDificultad(), r.getMovimientos(),
                            r.getTiempoSegundos(), r.getFecha()
                        });
                    }
                    JScrollPane scroll = new JScrollPane(new JTable(modelo));
                    scroll.setPreferredSize(new Dimension(480, 220));
                    JOptionPane.showMessageDialog(PanelPuzzle.this, scroll, "Mejores tiempos", JOptionPane.PLAIN_MESSAGE);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(PanelPuzzle.this, e.getCause().getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }
}