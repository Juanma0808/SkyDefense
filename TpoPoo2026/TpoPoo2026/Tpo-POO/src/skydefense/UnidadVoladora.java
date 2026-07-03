package skydefense;

/**
 * Clase abstracta que representa cualquier unidad que vuela en el juego.
 * Contiene los atributos comunes a Avion, Dron y Misil.
 */
public abstract class UnidadVoladora {

    /** Límites del campo de juego, compartidos por todas las unidades voladoras. */
    public static final double POS_MIN     = 0;
    public static final double POS_MAX     = 1000;
    public static final double ALTITUD_MIN = 1000;
    public static final double ALTITUD_MAX = 5000;

    protected double  altitud;
    protected double  posicionX;
    protected double  velocidad;
    protected boolean activo;

    /** Mueve la unidad según su lógica propia. */
    public abstract void mover();

    public double  getAltitud()   { return altitud; }
    public double  getPosicionX() { return posicionX; }
    public double  getVelocidad() { return velocidad; }
    public boolean isActivo()     { return activo; }
}
