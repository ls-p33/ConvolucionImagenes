package ec.edu.uce.convolucion.vista;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;

public class PanelOnda extends JPanel {
    private double[] datos;
    private Color colorLinea;

    public PanelOnda(Color colorLinea) {
        this.colorLinea = colorLinea;
        setBackground(new Color(30, 32, 36));
    }

    public void actualizarDatos(double[] nuevosDatos) {
        this.datos = nuevosDatos;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (datos == null || datos.length < 2) {
            return;
        }

        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(colorLinea);
        g2.setStroke(new BasicStroke(2.0f));

        int ancho = getWidth();
        int alto = getHeight();
        int centroY = alto / 2;

        for (int i = 0; i < datos.length - 1; i++) {
            int x1 = (i * ancho) / datos.length;
            int y1 = centroY - (int) (datos[i] * (centroY - 20));
            int x2 = ((i + 1) * ancho) / datos.length;
            int y2 = centroY - (int) (datos[i + 1] * (centroY - 20));
            g2.drawLine(x1, y1, x2, y2);
        }
    }
}

