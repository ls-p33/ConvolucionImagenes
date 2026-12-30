package ec.edu.uce.convolucion.vista;

import ec.edu.uce.convolucion.dominio.Kernel;
import ec.edu.uce.convolucion.logica.Convolucion1D;
import ec.edu.uce.convolucion.logica.Convolucion2D;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;

public class Interfaz extends JFrame {

    private JLabel lblOriginal;
    private JLabel lblFiltrada;
    private JComboBox<Kernel> comboKernels2D;
    private JTextField[][] celdasMatriz;
    private BufferedImage imagenActual;

    private JComboBox<String> comboKernels1D;
    private PanelOnda panelOndaOriginal;
    private PanelOnda panelOndaFiltrada;
    private double[] senalActual;

    private final Color FONDO_OSCURO = new Color(30, 32, 36);
    private final Color PANEL_OSCURO = new Color(40, 44, 52);
    private final Color AZUL = new Color(56, 139, 253);
    private final Color VERDE = new Color(46, 160, 67);
    private final Color BLANCO = new Color(240, 246, 252);
    private final Color GRIS_BORDE = new Color(68, 76, 86);

    public Interfaz() {
        setTitle("CONVOIMAG - Convolución Discreta 1D y 2D");
        setSize(1150, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(FONDO_OSCURO);
        setLayout(new BorderLayout());

        add(crearEncabezado(), BorderLayout.NORTH);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setFont(new Font("Segoe UI", Font.BOLD, 14));
        pestanas.addTab("1. Imágenes (Convolución 2D)", crearPanelImagenes());
        pestanas.addTab("2. Audio / Señales (Convolución 1D)", crearPanelAudio());
        add(pestanas, BorderLayout.CENTER);
    }

    private JPanel crearEncabezado() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(PANEL_OSCURO);
        header.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titulo = new JLabel("CONVOIMAG • SISTEMA DE FILTRADO POR CONVOLUCIÓN MATRICIAL");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titulo.setForeground(BLANCO);

        JLabel subtitulo = new JLabel("Álgebra Lineal • Facultad de Ingeniería y Ciencias Aplicadas (UCE)");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitulo.setForeground(new Color(150, 160, 175));

        header.add(titulo, BorderLayout.NORTH);
        header.add(subtitulo, BorderLayout.SOUTH);
        return header;
    }

    private JPanel crearPanelImagenes() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO_OSCURO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel visores = new JPanel(new GridLayout(1, 2, 20, 0));
        visores.setBackground(FONDO_OSCURO);

        lblOriginal = new JLabel("Sube una imagen JPG o PNG", SwingConstants.CENTER);
        lblOriginal.setForeground(Color.LIGHT_GRAY);
        lblFiltrada = new JLabel("Aquí aparecerá el resultado", SwingConstants.CENTER);
        lblFiltrada.setForeground(Color.LIGHT_GRAY);

        visores.add(crearCajaConTitulo(lblOriginal, "MATRIZ DE ENTRADA (Original)"));
        visores.add(crearCajaConTitulo(lblFiltrada, "MATRIZ DE SALIDA (Convolucionada)"));
        panel.add(visores, BorderLayout.CENTER);

        // Panel derecho de controles
        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(PANEL_OSCURO);
        lateral.setPreferredSize(new Dimension(280, 0));
        lateral.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnSubir = crearBoton("Subir Imagen...", AZUL);
        btnSubir.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                subirImagen();
            }
        });

        comboKernels2D = new JComboBox<>(Kernel.obtenerKernels2D());
        comboKernels2D.setMaximumSize(new Dimension(240, 35));
        comboKernels2D.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarNumerosMatriz();
            }
        });

        celdasMatriz = new JTextField[3][3];
        JPanel cuadricula = new JPanel(new GridLayout(3, 3, 6, 6));
        cuadricula.setBackground(PANEL_OSCURO);
        cuadricula.setMaximumSize(new Dimension(240, 130));

        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                celdasMatriz[i][j] = new JTextField();
                celdasMatriz[i][j].setHorizontalAlignment(JTextField.CENTER);
                celdasMatriz[i][j].setFont(new Font("Consolas", Font.BOLD, 14));
                celdasMatriz[i][j].setBackground(FONDO_OSCURO);
                celdasMatriz[i][j].setForeground(BLANCO);
                celdasMatriz[i][j].setBorder(new LineBorder(GRIS_BORDE));
                celdasMatriz[i][j].setEditable(false);
                cuadricula.add(celdasMatriz[i][j]);
            }
        }

        JButton btnAplicar = crearBoton("Aplicar Convolución 2D", VERDE);
        btnAplicar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarImagen();
            }
        });

        lateral.add(crearEtiqueta("1. ARCHIVO DE ENTRADA"));
        lateral.add(Box.createRigidArea(new Dimension(0, 8)));
        lateral.add(btnSubir);
        lateral.add(Box.createRigidArea(new Dimension(0, 20)));
        lateral.add(crearEtiqueta("2. SELECCIONAR KERNEL"));
        lateral.add(Box.createRigidArea(new Dimension(0, 8)));
        lateral.add(comboKernels2D);
        lateral.add(Box.createRigidArea(new Dimension(0, 20)));
        lateral.add(crearEtiqueta("3. MATRIZ MÁSCARA (3x3)"));
        lateral.add(Box.createRigidArea(new Dimension(0, 8)));
        lateral.add(cuadricula);
        lateral.add(Box.createRigidArea(new Dimension(0, 25)));
        lateral.add(btnAplicar);

        panel.add(lateral, BorderLayout.EAST);
        mostrarNumerosMatriz();
        return panel;
    }

    private JPanel crearPanelAudio() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(FONDO_OSCURO);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel ondas = new JPanel(new GridLayout(2, 1, 0, 15));
        ondas.setBackground(FONDO_OSCURO);
        panelOndaOriginal = new PanelOnda(AZUL);
        panelOndaFiltrada = new PanelOnda(VERDE);

        ondas.add(crearCajaConTitulo(panelOndaOriginal, "VECTOR DE ENTRADA x[n] (Señal Original)"));
        ondas.add(crearCajaConTitulo(panelOndaFiltrada, "VECTOR DE SALIDA y[n] (Señal Filtrada)"));
        panel.add(ondas, BorderLayout.CENTER);

        JPanel lateral = new JPanel();
        lateral.setLayout(new BoxLayout(lateral, BoxLayout.Y_AXIS));
        lateral.setBackground(PANEL_OSCURO);
        lateral.setPreferredSize(new Dimension(280, 0));
        lateral.setBorder(new EmptyBorder(20, 20, 20, 20));

        JButton btnWav = crearBoton("Subir Audio (.wav)", AZUL);
        btnWav.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                subirAudio();
            }
        });

        JButton btnDemo = crearBoton("Generar Señal con Ruido", new Color(130, 80, 223));
        btnDemo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                senalActual = Convolucion1D.generarSenalConRuido();
                panelOndaOriginal.actualizarDatos(senalActual);
            }
        });

        String[] filtros1D = {"Suavizado (Filtro Paso Bajo)", "Detección de Picos (Paso Alto)"};
        comboKernels1D = new JComboBox<>(filtros1D);
        comboKernels1D.setMaximumSize(new Dimension(240, 35));

        JButton btnAplicar1D = crearBoton("Aplicar Convolución 1D", VERDE);
        btnAplicar1D.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                procesarAudio();
            }
        });

        lateral.add(crearEtiqueta("1. SEÑAL DE AUDIO"));
        lateral.add(Box.createRigidArea(new Dimension(0, 8)));
        lateral.add(btnWav);
        lateral.add(Box.createRigidArea(new Dimension(0, 10)));
        lateral.add(btnDemo);
        lateral.add(Box.createRigidArea(new Dimension(0, 25)));
        lateral.add(crearEtiqueta("2. VECTOR KERNEL h[n]"));
        lateral.add(Box.createRigidArea(new Dimension(0, 8)));
        lateral.add(comboKernels1D);
        lateral.add(Box.createRigidArea(new Dimension(0, 25)));
        lateral.add(btnAplicar1D);

        panel.add(lateral, BorderLayout.EAST);
        return panel;
    }

    private void mostrarNumerosMatriz() {
        Kernel seleccionado = (Kernel) comboKernels2D.getSelectedItem();
        if (seleccionado == null) return;

        double[][] m = seleccionado.getMatriz();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (m[i][j] == (int) m[i][j]) {
                    celdasMatriz[i][j].setText(String.valueOf((int) m[i][j]));
                } else {
                    celdasMatriz[i][j].setText(String.format("%.2f", m[i][j]));
                }
            }
        }
    }

    private void subirImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File archivo = selector.getSelectedFile();
                imagenActual = ImageIO.read(archivo);
                mostrarImagenAjustada(imagenActual, lblOriginal);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "No se pudo cargar la imagen.");
            }
        }
    }
    private void procesarImagen() {
        if (imagenActual == null) {
            JOptionPane.showMessageDialog(this, "Primero sube una imagen.");
            return;
        }
        Kernel seleccionado = (Kernel) comboKernels2D.getSelectedItem();
        BufferedImage resultado = Convolucion2D.aplicarFiltro(imagenActual, seleccionado.getMatriz());
        mostrarImagenAjustada(resultado, lblFiltrada);
    }
    private void subirAudio() {
        JFileChooser selector = new JFileChooser();
        selector.setFileFilter(new FileNameExtensionFilter("Archivos WAV", "wav"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                senalActual = Convolucion1D.leerArchivoWav(selector.getSelectedFile());
                panelOndaOriginal.actualizarDatos(senalActual);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error leyendo el WAV. Usa el botón 'Generar Señal con Ruido'.");
            }
        }
    }
    private void procesarAudio() {
        if (senalActual == null) {
            JOptionPane.showMessageDialog(this, "Primero carga un audio o genera una señal.");
            return;
        }
        double[] kernel1D;
        if (comboKernels1D.getSelectedIndex() == 0) {
            kernel1D = Convolucion1D.getKernelSuavizado();
        } else {
            kernel1D = Convolucion1D.getKernelBordes();
        }
        double[] filtrada = Convolucion1D.aplicarFiltro(senalActual, kernel1D);
        panelOndaFiltrada.actualizarDatos(filtrada);
    }
    private void mostrarImagenAjustada(BufferedImage img, JLabel destino) {
        double escala = Math.min(370.0 / img.getWidth(), 420.0 / img.getHeight());
        int nuevoAncho = (int) (img.getWidth() * escala);
        int nuevoAlto = (int) (img.getHeight() * escala);
        Image escalada = img.getScaledInstance(nuevoAncho, nuevoAlto, Image.SCALE_SMOOTH);
        destino.setIcon(new ImageIcon(escalada));
        destino.setText("");
    }
    private JPanel crearCajaConTitulo(JComponent contenido, String titulo) {
        JPanel caja = new JPanel(new BorderLayout());
        caja.setBackground(PANEL_OSCURO);
        caja.setBorder(new LineBorder(GRIS_BORDE));
        JLabel cabecera = new JLabel("  " + titulo);
        cabecera.setPreferredSize(new Dimension(0, 30));
        cabecera.setFont(new Font("Segoe UI", Font.BOLD, 12));
        cabecera.setForeground(BLANCO);
        cabecera.setOpaque(true);
        cabecera.setBackground(new Color(48, 54, 61));
        caja.add(cabecera, BorderLayout.NORTH);
        caja.add(contenido, BorderLayout.CENTER);
        return caja;
    }
    private JLabel crearEtiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(150, 160, 175));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }
    private JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setBackground(fondo);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setMaximumSize(new Dimension(240, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new Interfaz().setVisible(true);
            }
        });
    }
}

