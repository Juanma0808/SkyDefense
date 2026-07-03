package skydefense;

public class Explosion {

    private final double distanciaAlAvion;
    private final double posX;
    private final double altitud;

    public Explosion(double distanciaAlAvion, double posX, double altitud) {
        this.distanciaAlAvion = distanciaAlAvion;
        this.posX             = posX;
        this.altitud          = altitud;
    }

    public int calcularDano() {
        if (distanciaAlAvion < 20)   return -1;
        if (distanciaAlAvion < 80)   return 40;
        if (distanciaAlAvion <= 150) return 20;
        return 0;
    }

    public int calcularPuntaje() {
        if (distanciaAlAvion > 150) return 40;
        if (distanciaAlAvion >= 80) return 20;
        return 0;
    }

    public double getDistanciaAlAvion() { return distanciaAlAvion; }
    public double getPosX()             { return posX; }
    public double getAltitud()          { return altitud; }
}
