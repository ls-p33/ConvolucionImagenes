package ec.edu.uce.convolucion.dominio;

public class Kernel {
    private String nombre;
    private double[][] matriz;

    public Kernel(String nombre, double[][] matriz) {
        this.nombre = nombre;
        this.matriz = matriz;
    }

    public String getNombre() {
        return nombre;
    }

    public double[][] getMatriz() {
        return matriz;
    }

    @Override
    public String toString() {
        return nombre; // Esto hace que el JComboBox muestre el nombre limpio
    }

    // Kernels predefinidos de Álgebra Lineal
    public static Kernel[] obtenerKernels2D() {
        double[][] bordes = {
                {-1, -1, -1},
                {-1,  8, -1},
                {-1, -1, -1}
        };
        double[][] enfoque = {
                { 0, -1,  0},
                {-1,  5, -1},
                { 0, -1,  0}
        };
        double[][] desenfoque = {
                {1.0 / 9, 1.0 / 9, 1.0 / 9},
                {1.0 / 9, 1.0 / 9, 1.0 / 9},
                {1.0 / 9, 1.0 / 9, 1.0 / 9}
        };
        double[][] repujado = {
                {-2, -1, 0},
                {-1,  1, 1},
                { 0,  1, 2}
        };
        double[][] identidad = {
                {0, 0, 0},
                {0, 1, 0},
                {0, 0, 0}
        };

        Kernel[] lista = new Kernel[5];
        lista[0] = new Kernel("Detección de Bordes", bordes);
        lista[1] = new Kernel("Enfoque (Nitidez)", enfoque);
        lista[2] = new Kernel("Desenfoque (Blur)", desenfoque);
        lista[3] = new Kernel("Repujado (Emboss)", repujado);
        lista[4] = new Kernel("Identidad (Original)", identidad);
        return lista;
    }
}

