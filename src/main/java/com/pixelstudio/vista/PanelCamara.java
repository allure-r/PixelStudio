package com.pixelstudio.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import com.pixelstudio.excepciones.ArchivoException;
import com.pixelstudio.excepciones.CamaraException;

import com.pixelstudio.modelo.estrategia.CatalogoEstrategias;
import com.pixelstudio.modelo.estrategia.EstrategiaPixelArt;

import com.pixelstudio.servicio.GestorCamara;
import com.pixelstudio.servicio.GestorImagenes;
import com.pixelstudio.servicio.ProcesadorImagen;

import com.pixelstudio.util.Constantes;

public class PanelCamara extends JPanel {
    private GestorImagenes gestorImagenes;
    private GestorCamara gestorCamara;
    private ProcesadorImagen procesadorImagen;
    private BufferedImage imagenOriginal;
    private BufferedImage imagenProcesada;
    private JLabel lblImagenOriginal;
    private JLabel lblImagenProcesada;
    private JLabel lblEstado;
    private JComboBox<EstrategiaPixelArt> cmbEstrategia;
    private JSlider sliderPixelado;
    private JButton btnIniciarCamara;
    private JButton btnCerrarCamara;
    private JButton btnCapturar;
    private JButton btnCargar;
    private JButton btnProcesar;
    private JButton btnRestaurar;
    private JButton btnEnviarEditor;
    private SwingWorker<Void, BufferedImage> transmision;
    private volatile BufferedImage ultimoFotograma;
    private Consumer<BufferedImage> accionEnviarEditor;
    
    public PanelCamara(Consumer<BufferedImage> accionEnviarEditor) {
        this.accionEnviarEditor = accionEnviarEditor;
        gestorImagenes = new GestorImagenes();
        gestorCamara = new GestorCamara();
        procesadorImagen = new ProcesadorImagen(CatalogoEstrategias.porDefecto());
        imagenOriginal = null;
        imagenProcesada = null;
        setLayout(new BorderLayout(10, 10));
        setBackground(Constantes.FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        crearInterfaz();
    }

    public PanelCamara() {
        this(null);
    }

    private void crearInterfaz() {
        JLabel titulo = new JLabel("CÁMARA Y PROCESAMIENTO DE IMÁGENES", SwingConstants.CENTER);
        titulo.setFont(new java.awt.Font("Arial", java.awt.Font.BOLD, 20));
        titulo.setForeground(Constantes.PURPURA);
        add(titulo, BorderLayout.NORTH);
        JPanel panelImagenes = new JPanel(new GridLayout(1, 2, 15, 10));
        panelImagenes.setBackground(Constantes.FONDO);
        lblImagenOriginal = crearVistaImagen("Imagen original");
        lblImagenProcesada = crearVistaImagen("Imagen procesada");
        panelImagenes.add(lblImagenOriginal);
        panelImagenes.add(lblImagenProcesada);
        add(panelImagenes, BorderLayout.CENTER);
        JPanel panelInferior = new JPanel(new BorderLayout(10, 10));
        panelInferior.setBackground(Constantes.FONDO);
        JPanel panelCamara = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelCamara.setBackground(Constantes.FONDO);
        
        btnIniciarCamara = crearBoton("Iniciar cámara");
        btnCerrarCamara = crearBoton("Cerrar cámara");
        btnCapturar = crearBoton("Capturar imagen");
        btnCargar = crearBoton("Cargar imagen");

        btnIniciarCamara.addActionListener(e -> iniciarCamara());
        btnCerrarCamara.addActionListener(e -> cerrarCamara());
        btnCapturar.addActionListener(e -> capturarImagen());
        btnCargar.addActionListener(e -> cargarImagen());

        panelCamara.add(btnIniciarCamara);
        panelCamara.add(btnCerrarCamara);
        panelCamara.add(btnCapturar);
        panelCamara.add(btnCargar);
        JPanel panelProcesamiento = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelProcesamiento.setBackground(Constantes.FONDO);

        cmbEstrategia = new JComboBox<>(CatalogoEstrategias.todas().toArray(new EstrategiaPixelArt[0]));
        sliderPixelado = new JSlider(2, 20, 8);
        sliderPixelado.setPreferredSize(new Dimension(130, 40));
        sliderPixelado.setBackground(Constantes.FONDO);

        btnProcesar = crearBoton("Procesar imagen");
        btnRestaurar = crearBoton("Restaurar imagen");

        btnProcesar.addActionListener(e -> procesarImagen());
        btnRestaurar.addActionListener(e -> restaurarImagen());

        panelProcesamiento.add(new JLabel("Estrategia:"));
        panelProcesamiento.add(cmbEstrategia);
        panelProcesamiento.add(new JLabel("Nivel de pixelado:"));
        panelProcesamiento.add(sliderPixelado);
        panelProcesamiento.add(btnProcesar);
        panelProcesamiento.add(btnRestaurar);
        JPanel panelEnvio = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        panelEnvio.setBackground(Constantes.FONDO);
        
        btnEnviarEditor = crearBoton("Enviar al editor");
        btnEnviarEditor.setEnabled(false);
        btnEnviarEditor.addActionListener(e -> enviarAlEditor());
        panelEnvio.add(btnEnviarEditor);

        JPanel panelControles = new JPanel(new GridLayout(3, 1, 5, 5));
        panelControles.setBackground(Constantes.FONDO);
        panelControles.add(panelCamara);
        panelControles.add(panelProcesamiento);
        panelControles.add(panelEnvio);
        panelInferior.add(panelControles, BorderLayout.CENTER);

        lblEstado = new JLabel("Selecciona una imagen o inicia la cámara");
        lblEstado.setForeground(Constantes.PURPURA);
        lblEstado.setHorizontalAlignment(SwingConstants.CENTER);
        panelInferior.add(lblEstado, BorderLayout.SOUTH);
        add(panelInferior, BorderLayout.SOUTH);
    }

    private JLabel crearVistaImagen(String texto) {
        JLabel etiqueta = new JLabel(texto, SwingConstants.CENTER);
        etiqueta.setPreferredSize(new Dimension(350, 300));
        etiqueta.setMinimumSize(new Dimension(250, 200));
        etiqueta.setOpaque(true);
        etiqueta.setBackground(Color.WHITE);
        etiqueta.setForeground(Constantes.PURPURA);
        etiqueta.setBorder(BorderFactory.createLineBorder(Constantes.ROSA, 2));
        return etiqueta;
    }

    private JButton crearBoton(String texto) {
        return Estilos.crearBoton(texto, Constantes.ROSA);
    }

    private void iniciarCamara() {
        if (transmision != null && !transmision.isDone()) {
            lblEstado.setText("La cámara ya está en uso");
            return;
        }
        ultimoFotograma = null;
        lblEstado.setText("Iniciando cámara...");
        transmision = new SwingWorker<Void, BufferedImage>() {
            @Override
            protected Void doInBackground() throws Exception {
                gestorCamara.iniciarCamara();
                try {
                    while (!isCancelled()) {
                        BufferedImage fotograma = gestorCamara.capturarImagen();
                        if (fotograma != null) {
                            publish(fotograma);
                        }
                        Thread.sleep(100);
                    }
                } catch (InterruptedException e) {
                } catch (CamaraException e) {
                    if (!isCancelled()) {
                        throw e;
                    }
                } finally {
                    gestorCamara.cerrarCamara();
                }
                return null;
            }
            @Override
            protected void process(List<BufferedImage> fotogramas) {
                BufferedImage ultimo = fotogramas.get(fotogramas.size() - 1);
                ultimoFotograma = ultimo;
                mostrarImagen(ultimo, lblImagenOriginal);
                lblEstado.setText("Cámara encendida");
            }
            @Override
            protected void done() {
                try {
                    get();
                    lblEstado.setText("Cámara apagada");
                } catch (CancellationException e) {
                    lblEstado.setText("Cámara apagada");
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    lblEstado.setText("No se pudo usar la cámara");
                    JOptionPane.showMessageDialog(PanelCamara.this, e.getCause().getMessage(), Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        transmision.execute();
    }

    private void capturarImagen() {
        BufferedImage fotograma = ultimoFotograma;
        if (fotograma == null) {
            JOptionPane.showMessageDialog(this, "Primero debes iniciar la cámara y esperar a que aparezca la imagen.", Constantes.NOMBRE_APLICACION, JOptionPane.WARNING_MESSAGE);
            return;
        }
        imagenOriginal = fotograma;
        imagenProcesada = null;
        btnEnviarEditor.setEnabled(false);
        mostrarImagen(imagenOriginal, lblImagenOriginal);
        lblImagenProcesada.setIcon(null);
        lblImagenProcesada.setText("Imagen procesada");
        lblEstado.setText("Imagen capturada correctamente");
    }

    private void cerrarCamara() {
        detenerTransmision();
        lblEstado.setText("Cámara apagada");
    }

    public void detenerTransmision() {
        if (transmision != null && !transmision.isDone()) {
            transmision.cancel(true);
        }
    }

    private void cargarImagen() {
        try {
            File archivo = SelectorArchivos.elegirImagen(this);
            if (archivo == null) {
                return;
            }
            BufferedImage imagen = gestorImagenes.cargarImagen(archivo);
            imagenOriginal = imagen;
            imagenProcesada = null;
            btnEnviarEditor.setEnabled(false);
            mostrarImagen(imagenOriginal, lblImagenOriginal);
            lblImagenProcesada.setIcon(null);
            lblImagenProcesada.setText("Imagen procesada");
            lblEstado.setText("Imagen cargada correctamente");
        } catch (ArchivoException e) {
            JOptionPane.showMessageDialog(this,e.getMessage(),Constantes.NOMBRE_APLICACION,JOptionPane.ERROR_MESSAGE);
        }
    }

    private void procesarImagen() {
        if (imagenOriginal == null) {
            JOptionPane.showMessageDialog(this, "Primero debes cargar o capturar una imagen.", Constantes.NOMBRE_APLICACION, JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            EstrategiaPixelArt estrategia = (EstrategiaPixelArt) cmbEstrategia.getSelectedItem();
            procesadorImagen.setEstrategia(estrategia);
            imagenProcesada = procesadorImagen.procesar(imagenOriginal, sliderPixelado.getValue());
            if (imagenProcesada != null) {
                mostrarImagen(imagenProcesada, lblImagenProcesada);
                btnEnviarEditor.setEnabled(accionEnviarEditor != null);
                lblEstado.setText("Imagen procesada correctamente");
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog( this, e.getMessage(), Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
        }
    }

    private void enviarAlEditor() {
        if (imagenProcesada == null) {
            JOptionPane.showMessageDialog(this, "Primero debes procesar una imagen.", Constantes.NOMBRE_APLICACION, JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (accionEnviarEditor == null) {
            JOptionPane.showMessageDialog(this, "No se ha establecido la conexión con el editor.", Constantes.NOMBRE_APLICACION, JOptionPane.ERROR_MESSAGE);
            return;
        }
        accionEnviarEditor.accept(imagenProcesada);
        lblEstado.setText("Imagen enviada al editor correctamente");
    }

    private void mostrarImagen(BufferedImage imagen, JLabel etiqueta) {
        if (imagen == null) {
            return;
        }
        int ancho = etiqueta.getWidth();
        int alto = etiqueta.getHeight();
        if (ancho <= 0 || alto <= 0) {
            ancho = 350;
            alto = 300;
        }
        Image imagenEscalada = imagen.getScaledInstance(ancho - 20, alto - 20, Image.SCALE_SMOOTH);
        etiqueta.setText("");
        etiqueta.setIcon(new ImageIcon(imagenEscalada));
    }

    private void restaurarImagen() {
        if (imagenOriginal == null) {
            JOptionPane.showMessageDialog(this, "No hay una imagen para restaurar.", Constantes.NOMBRE_APLICACION, JOptionPane.WARNING_MESSAGE);
            return;
        }
        imagenProcesada = null;
        btnEnviarEditor.setEnabled(false);
        mostrarImagen(imagenOriginal, lblImagenOriginal);
        lblImagenProcesada.setIcon(null);
        lblImagenProcesada.setText("Imagen procesada");
        lblEstado.setText("Imagen original restaurada");
    }

    public void cerrarRecursos() {
        detenerTransmision();
        gestorCamara.cerrarCamara();
    }
}