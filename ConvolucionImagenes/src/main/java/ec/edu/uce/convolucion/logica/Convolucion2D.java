package ec.edu.uce.convolucion.logica;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class Convolucion2D {

    public static BufferedImage aplicarFiltro(BufferedImage imagenOriginal, double[][] kernel) {
        int ancho = imagenOriginal.getWidth();
        int alto = imagenOriginal.getHeight();
        BufferedImage imagenSalida = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);

        // Recorremos toda la matriz de píxeles (filas y columnas)
        for (int y = 0; y < alto; y++) {
            for (int x = 0; x < ancho; x++) {
                double sumaRojo = 0;
                double sumaVerde = 0;
                double sumaAzul = 0;

                // Recorremos el vecindario 3x3 alrededor del píxel (x, y)
                for (int filaK = -1; filaK <= 1; filaK++) {
                    for (int colK = -1; colK <= 1; colK++) {
                        int posX = x + colK;
                        int posY = y + filaK;

                        // Zero-Padding: solo sumamos si está dentro de los bordes de la imagen
                        if (posX >= 0 && posX < ancho && posY >= 0 && posY < alto) {
                            Color pixel = new Color(imagenOriginal.getRGB(posX, posY));
                            double peso = kernel[filaK + 1][colK + 1];

                            sumaRojo += pixel.getRed() * peso;
                            sumaVerde += pixel.getGreen() * peso;
                            sumaAzul += pixel.getBlue() * peso;
                        }
                    }
                }

                // Aseguramos que los valores queden entre 0 y 255
                int r = limitarColor(sumaRojo);
                int g = limitarColor(sumaVerde);
                int b = limitarColor(sumaAzul);

                Color nuevoColor = new Color(r, g, b);
                imagenSalida.setRGB(x, y, nuevoColor.getRGB());
            }
        }
        return imagenSalida;
    }

    private static int limitarColor(double valor) {
        int entero = (int) Math.round(valor);
        if (entero < 0) return 0;
        if (entero > 255) return 255;
        return entero;
    }
}

