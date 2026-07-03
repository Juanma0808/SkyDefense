package skydefense;

// Tests del negocio para la Fase C.
// No usa frameworks externos: se ejecuta como un main con chequeos simples.
public class TestJuego {

    private static int pasados = 0;
    private static int fallidos = 0;

    public static void main(String[] args) {
        System.out.println("===== TESTS SKY DEFENSE =====");

        testAvionLimitesAltitud();
        testAvionLimitesPosicion();
        testAvionEnergiaNoNegativa();
        testExplosionDanioYPuntaje();
        testJugadorVidaExtra();
        testJugadorNoQuedaConVidasNegativas();
        testNivelIncremento15Porciento();
        testMisilDetonacionEnRango();
        testEscuadronMaximo4Activos();
        testAvanzarNivelSuma300();
        testUnidadVoladoraHerencia();
        resumen();
    }

    // El avion no puede pasar de 5000 ni bajar de 1000 metros.
    private static void testAvionLimitesAltitud() {
        Avion avion = new Avion();
        for (int i = 0; i < 1000; i++) avion.moverVertical(avion.getVelocidad());
        chequear("Altitud maxima 5000", avion.getAltitud() == UnidadVoladora.ALTITUD_MAX);

        for (int i = 0; i < 1000; i++) avion.moverVertical(-avion.getVelocidad());
        chequear("Altitud minima 1000", avion.getAltitud() == UnidadVoladora.ALTITUD_MIN);
    }

    // El avion no puede salirse de la pantalla.
    private static void testAvionLimitesPosicion() {
        Avion avion = new Avion();
        avion.setPasoHorizontal(-avion.getVelocidad());
        for (int i = 0; i < 1000; i++) avion.mover();
        chequear("Posicion no menor a 0", avion.getPosicionX() == UnidadVoladora.POS_MIN);

        avion.setPasoHorizontal(avion.getVelocidad());
        for (int i = 0; i < 1000; i++) avion.mover();
        chequear("Posicion no mayor a 1000", avion.getPosicionX() == UnidadVoladora.POS_MAX);
    }

    // La energia no puede quedar negativa.
    private static void testAvionEnergiaNoNegativa() {
        Avion avion = new Avion();
        avion.recibirDano(200);
        chequear("Energia no negativa", avion.getEnergia() == 0);
        chequear("Avion destruido con energia 0", avion.estaDestruido());
    }

    // Daño (coeficiente) y puntaje segun cada rango de distancia.
    private static void testExplosionDanioYPuntaje() {
        // distancia > 150: 40 puntos, sin daño (coef 0)
        Explosion lejos = new Explosion(200, 0, 0);
        chequear("Dist 200 -> 40 puntos",  lejos.calcularPuntaje() == 40);
        chequear("Dist 200 -> sin daño",   lejos.calcularDano()    == 0);

        // distancia 80-150: 20 puntos, coeficiente 20
        Explosion media = new Explosion(100, 0, 0);
        chequear("Dist 100 -> 20 puntos",  media.calcularPuntaje() == 20);
        chequear("Dist 100 -> coef 20",    media.calcularDano()    == 20);

        // distancia 20-80: 0 puntos, coeficiente 40
        Explosion cerca = new Explosion(50, 0, 0);
        chequear("Dist 50 -> 0 puntos",    cerca.calcularPuntaje() == 0);
        chequear("Dist 50 -> coef 40",     cerca.calcularDano()    == 40);

        // distancia < 20: pierde vida (coeficiente -1)
        Explosion muyCerca = new Explosion(10, 0, 0);
        chequear("Dist 10 -> 0 puntos",    muyCerca.calcularPuntaje() == 0);
        chequear("Dist 10 -> pierde vida", muyCerca.calcularDano()    == -1);
    }

    // Al alcanzar 1000 puntos gana una vida extra.
    private static void testJugadorVidaExtra() {
        Jugador jugador = new Jugador();
        int vidasIniciales = jugador.getVidas();
        jugador.sumarPuntos(1000);
        chequear("Vida extra al llegar a 1000", jugador.getVidas() == vidasIniciales + 1);

        jugador.sumarPuntos(1000);
        chequear("Otra vida extra al llegar a 2000", jugador.getVidas() == vidasIniciales + 2);
    }

    // Las vidas nunca quedan negativas.
    private static void testJugadorNoQuedaConVidasNegativas() {
        Jugador jugador = new Jugador();
        for (int i = 0; i < 10; i++) jugador.perderVida();
        chequear("Vidas no negativas", jugador.getVidas() == 0);
        chequear("Jugador no esta vivo", !jugador.estaVivo());
    }

    // Cada nivel incrementa las velocidades un 15%.
    private static void testNivelIncremento15Porciento() {
        Nivel nivel = new Nivel();
        double antesDron  = nivel.getMultiplicadorVelocidadDron();
        double antesMisil = nivel.getMultiplicadorVelocidadMisil();
        double antesFrq   = nivel.getFrecuenciaDisparo();

        nivel.incrementarDificultad();

        chequear("Mult dron +15%",
                Math.abs(nivel.getMultiplicadorVelocidadDron()  - antesDron  * 1.15) < 0.0001);
        chequear("Mult misil +15%",
                Math.abs(nivel.getMultiplicadorVelocidadMisil() - antesMisil * 1.15) < 0.0001);
        chequear("Frecuencia +15%",
                Math.abs(nivel.getFrecuenciaDisparo()           - antesFrq   * 1.15) < 0.0001);
        chequear("Numero de nivel sube a 2", nivel.getNumero() == 2);
    }

    // La altitud de detonacion siempre cae entre 1200 y la altitud de lanzamiento.
    private static void testMisilDetonacionEnRango() {
        boolean enRango = true;
        for (int i = 0; i < 1000; i++) {
            Misil misil = new Misil(500, 5000, 60);
            double det = misil.getAltitudDetonacion();
            if (det < Misil.DETONACION_MIN || det > Misil.DETONACION_MAX) {
                enRango = false;
            }
        }
        chequear("Detonacion siempre entre 1200 y 4500", enRango);
    }

    // Nunca puede haber mas de 4 drones activos.
    private static void testEscuadronMaximo4Activos() {
        Escuadron escuadron = new Escuadron(10, 1.0, 1.0);
        escuadron.desplegarDrones();
        chequear("Maximo 4 drones activos", escuadron.getActivos().size() == Escuadron.MAX_ACTIVOS);
    }

    // Avanzar de nivel otorga 300 puntos y sube el numero de nivel.
    private static void testAvanzarNivelSuma300() {
        ControladorJuego controlador = new ControladorJuego();
        controlador.iniciarJuego(1);
        int puntajeAntes = controlador.getJugador().getPuntaje();
        controlador.avanzarNivel();
        chequear("Avanzar nivel suma 300 puntos",
                controlador.getJugador().getPuntaje() == puntajeAntes + 300);
        chequear("Avanzar nivel sube a nivel 2",
                controlador.getNivelActual().getNumero() == 2);
    }

    // Avion, Dron y Misil son instancias de UnidadVoladora.
    private static void testUnidadVoladoraHerencia() {
        UnidadVoladora avion = new Avion();
        UnidadVoladora dron  = new Dron(1, 1.0, 1.0);
        UnidadVoladora misil = new Misil(500, 5000, 60);
        chequear("Avion es UnidadVoladora", avion instanceof UnidadVoladora);
        chequear("Dron  es UnidadVoladora", dron  instanceof UnidadVoladora);
        chequear("Misil es UnidadVoladora", misil instanceof UnidadVoladora);
    }


    private static void chequear(String nombre, boolean condicion) {
        if (condicion) {
            pasados++;
            System.out.println("[OK]    " + nombre);
        } else {
            fallidos++;
            System.out.println("[FALLO] " + nombre);
        }
    }

    private static void resumen() {
        System.out.println("=============================");
        System.out.println("Pasados: " + pasados + " | Fallidos: " + fallidos);
        if (fallidos == 0) System.out.println("TODOS LOS TESTS PASARON");
    }
}
