package skydefense;

/**
 * Representa el nivel actual del juego.
 * Controla la dificultad mediante multiplicadores de velocidad independientes
 * para drones y misiles, y la frecuencia de disparo.
 * Cada llamada a incrementarDificultad() aumenta todos los valores un 15%.
 */
public class Nivel {

    public static final double FACTOR_INCREMENTO = 1.15;

    private int    numero;
    private double multiplicadorVelocidadDron;
    private double multiplicadorVelocidadMisil;
    private double frecuenciaDisparo;

    public Nivel() {
        numero                    = 1;
        multiplicadorVelocidadDron  = 1.0;
        multiplicadorVelocidadMisil = 1.0;
        frecuenciaDisparo           = 1.0;
    }

    public void incrementarDificultad() {
        numero++;
        aumentarVelocidadDrone();
        aumentarVelocidadMisil();
        aumentarFrecuencia();
    }

    private void aumentarVelocidadDrone() { multiplicadorVelocidadDron  *= FACTOR_INCREMENTO; }
    private void aumentarVelocidadMisil() { multiplicadorVelocidadMisil *= FACTOR_INCREMENTO; }
    private void aumentarFrecuencia()     { frecuenciaDisparo           *= FACTOR_INCREMENTO; }

    public int    getNumero()                     { return numero; }
    public double getMultiplicadorVelocidadDron()  { return multiplicadorVelocidadDron; }
    public double getMultiplicadorVelocidadMisil() { return multiplicadorVelocidadMisil; }
    public double getFrecuenciaDisparo()           { return frecuenciaDisparo; }

    @Override
    public String toString() {
        return "Nivel: " + numero;
    }
}
