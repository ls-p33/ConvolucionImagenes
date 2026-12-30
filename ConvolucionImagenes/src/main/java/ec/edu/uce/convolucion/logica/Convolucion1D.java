package ec.edu.uce.convolucion.logica;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;

public class Convolucion1D {

    public static double[] getKernelSuavizado() {
        return new double[]{0.2, 0.2, 0.2, 0.2, 0.2};
    }

    public static double[] getKernelBordes() {
        return new double[]{-1.0, 2.0, -1.0};
    }

    public static double[] aplicarFiltro(double[] senal, double[] kernel) {
        int n = senal.length;
        int k = kernel.length;
        int centro = k / 2;
        double[] resultado = new double[n];

        for (int i = 0; i < n; i++) {
            double suma = 0;
            for (int j = 0; j < k; j++) {
                int indice = i + (j - centro);
                // Zero-Padding en los extremos del vector
                if (indice >= 0 && indice < n) {
                    suma += senal[indice] * kernel[j];
                }
            }
            resultado[i] = suma;
        }
        return resultado;
    }

    public static double[] generarSenalConRuido() {
        double[] datos = new double[350];
        for (int i = 0; i < datos.length; i++) {
            double onda = Math.sin(i * 0.08) * 0.7;
            double ruido = (Math.random() - 0.5) * 0.4;
            datos[i] = onda + ruido;
        }
        return datos;
    }

    public static double[] leerArchivoWav(File archivo) throws Exception {
        AudioInputStream audio = AudioSystem.getAudioInputStream(archivo);
        byte[] bytes = audio.readAllBytes();
        audio.close();

        int totalMuestras = Math.min(800, bytes.length / 2);
        double[] muestras = new double[totalMuestras];

        for (int i = 0; i < totalMuestras; i++) {
            int bajo = bytes[2 * i] & 0xFF;
            int alto = bytes[2 * i + 1];
            short valor = (short) ((alto << 8) | bajo);
            muestras[i] = valor / 32768.0;
        }
        return muestras;
    }
}

