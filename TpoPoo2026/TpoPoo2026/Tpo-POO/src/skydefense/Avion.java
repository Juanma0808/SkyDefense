package skydefense;

public class Avion extends UnidadVoladora {

    public static final int ENERGIA_MAX = 100;

    private int    energia;
    private double pasoHorizontal;

    public Avion() {
        posicionX      = 500;
        altitud        = 3000;
        velocidad      = 8.0;
        activo         = true;
        energia        = ENERGIA_MAX;
        pasoHorizontal = 0;
    }

    @Override
    public void mover() {
        posicionX += pasoHorizontal;
        if (posicionX > POS_MAX) posicionX = POS_MAX;
        if (posicionX < POS_MIN) posicionX = POS_MIN;
    }

    public void moverVertical(double valor) {
        altitud += valor;
        if (altitud > ALTITUD_MAX) altitud = ALTITUD_MAX;
        if (altitud < ALTITUD_MIN) altitud = ALTITUD_MIN;
    }

    public void recibirDano(int valor) {
        if (valor <= 0) return;
        energia -= valor;
        if (energia < 0) energia = 0;
    }

    /** Aplica un daño equivalente a un porcentaje de la energía máxima. */
    public void recibirDanoPorcentaje(int porcentaje) {
        recibirDano(ENERGIA_MAX * porcentaje / 100);
    }

    public void setPasoHorizontal(double paso) { this.pasoHorizontal = paso; }
    public boolean estaDestruido() { return energia <= 0; }
    public int     getEnergia()    { return energia; }

    @Override
    public String toString() {
        return "Avion -> PosX: " + posicionX + " | Altitud: " + altitud + " | Energia: " + energia;
    }
}
