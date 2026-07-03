package skydefense;

public class Jugador {

    public static final int VIDAS_INICIALES   = 3;
    public static final int PUNTOS_VIDA_EXTRA  = 1000;
    private int puntaje;
    private int vidas;
    private int proximaVidaExtra;

    public Jugador() {
        puntaje = 0;
        vidas = VIDAS_INICIALES;
        proximaVidaExtra = PUNTOS_VIDA_EXTRA;
    }

    public void sumarPuntos(int puntos) {
        if (puntos <= 0) {
            return;
        }
        puntaje += puntos;
        while (puntaje >= proximaVidaExtra) {
            ganarVidaExtra();
            proximaVidaExtra += PUNTOS_VIDA_EXTRA;
        }
    }

    public void perderVida() {
        if (vidas > 0) {
            vidas--;
        }
    }

    public void ganarVidaExtra() {
        vidas++;
    }

    public boolean estaVivo() {
        return vidas > 0;
    }

    public int getPuntaje() { return puntaje; }
    public int getVidas()   { return vidas; }

    @Override
    public String toString() {
        return "Puntaje: " + puntaje + " | Vidas: " + vidas;
    }
}
