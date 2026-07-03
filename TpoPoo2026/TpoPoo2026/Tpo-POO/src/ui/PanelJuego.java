package ui;

import skydefense.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class PanelJuego extends JPanel implements KeyListener {

    private static final double MUNDO_X_MIN   = UnidadVoladora.POS_MIN;
    private static final double MUNDO_X_MAX   = UnidadVoladora.POS_MAX;
    private static final double MUNDO_ALT_MIN = UnidadVoladora.ALTITUD_MIN;
    private static final double MUNDO_ALT_MAX = UnidadVoladora.ALTITUD_MAX;

    private static final Color C_FONDO       = new Color(8,   8,  24);
    private static final Color C_ESTRELLA    = new Color(200, 200, 220);
    private static final Color C_AVION       = new Color(80,  160, 255);
    private static final Color C_AVION_BODY  = new Color(40,  100, 200);
    private static final Color C_DRON        = new Color(160, 160, 160);
    private static final Color C_DRON_HELICE = new Color(90,   90,  90);
    private static final Color C_MISIL       = new Color(255,  60,  60);
    private static final Color C_EXP_EXT     = new Color(255, 100,  20);
    private static final Color C_EXP_CORE    = new Color(255, 220,  50);
    private static final Color C_HUD         = new Color(200, 230, 255);
    private static final Color C_ENERGIA_OK  = new Color(50,  220, 100);
    private static final Color C_ENERGIA_LOW = new Color(255,  80,  80);

    private static final int[][] ESTRELLAS = generarEstrellas(80);

    // ── Tick rate ──────────────────────────────────────────────────────────
    private static final int TICKS_POR_LOGICA = 3;
    private int frameCount = 0;

    // ── Explosiones visuales ───────────────────────────────────────────────
    private final List<ExplosionVisual> explosionesVisuales = new ArrayList<>();

    private boolean keyIzquierda, keyDerecha, keyArriba, keyAbajo;
    private boolean pausado       = false;
    private boolean escPresionada = false;   // evita que el auto-repeat re-alterne la pausa

    private final ControladorJuego controlador;
    private final Timer            timer;

    public PanelJuego(ControladorJuego controlador) {
        this.controlador = controlador;
        setPreferredSize(new Dimension(900, 650));
        setBackground(C_FONDO);
        setFocusable(true);
        addKeyListener(this);
        timer = new Timer(16, e -> gameLoop());
    }

    public void iniciar(int nivelInicial) {
        controlador.iniciarJuego(nivelInicial);
        timer.start();
    }

    public void detener() {
        timer.stop();
    }

    // ── Loop ──────────────────────────────────────────────────────────────

    private void gameLoop() {
        if (pausado) { repaint(); return; }   // congela la lógica, pero deja pintar el overlay
        procesarInput();
        frameCount++;
        if (frameCount >= TICKS_POR_LOGICA) {
            frameCount = 0;
            int nivelAntes = controlador.getNivelActual().getNumero();
            controlador.actualizarJuego();    // llena posicionesExplosiones
            if (!controlador.getPosicionesExplosiones().isEmpty())          Sonido.explosion();
            if (controlador.getNivelActual().getNumero() > nivelAntes)      Sonido.nivelSuperado();
            sincronizarExplosiones();         // las lee
            controlador.limpiarExplosiones(); // las limpia recién acá
        }
        avanzarExplosionesVisuales();
        repaint();
    }

    private void procesarInput() {
        if (keyIzquierda) controlador.moverAvion(false);
        if (keyDerecha)   controlador.moverAvion(true);
        if (keyArriba)    controlador.cambiarAltitud(true);
        if (keyAbajo)     controlador.cambiarAltitud(false);
    }

    /**
     * Crea una explosión visual por cada explosión que el controlador acumuló
     * en getPosicionesExplosiones() durante este tick de lógica.
     */
    private void sincronizarExplosiones() {
        for (double[] pos : controlador.getPosicionesExplosiones()) {
            explosionesVisuales.add(new ExplosionVisual(pos[0], pos[1]));
        }
    }

    private void avanzarExplosionesVisuales() {
        explosionesVisuales.removeIf(ExplosionVisual::avanzar);
    }

    // ── paintComponent ────────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W    = getWidth();
        int H    = getHeight();
        int hudH = 50;

        dibujarFondo(g2, W, H);
        dibujarMisiles(g2, W, H, hudH);
        dibujarDrones(g2, W, H, hudH);
        dibujarExplosiones(g2, W, H, hudH);
        dibujarAvion(g2, W, H, hudH);
        dibujarHUD(g2, W, hudH);
        if (pausado) dibujarPausa(g2, W, H);
    }

    // ── Fondo ─────────────────────────────────────────────────────────────

    private void dibujarFondo(Graphics2D g2, int W, int H) {
        g2.setColor(C_FONDO);
        g2.fillRect(0, 0, W, H);
        g2.setColor(C_ESTRELLA);
        for (int[] s : ESTRELLAS) {
            g2.fillRect(s[0] * W / 100, s[1] * H / 100, s[2], s[2]);
        }
    }

    // ── Avión ─────────────────────────────────────────────────────────────

    private void dibujarAvion(Graphics2D g2, int W, int H, int hudH) {
        Avion avion = controlador.getAvion();
        int x = toScreenX(avion.getPosicionX(), W);
        int y = toScreenY(avion.getAltitud(), H, hudH);

        g2.setColor(C_AVION_BODY);
        g2.fillRect(x - 10, y - 4, 20, 10);

        int[] px = { x - 10, x + 10, x };
        int[] py = { y - 4,  y - 4,  y - 18 };
        g2.setColor(C_AVION);
        g2.fillPolygon(px, py, 3);

        g2.setColor(C_AVION_BODY);
        g2.fillRect(x - 22, y, 44, 5);
    }

    // ── Drones ────────────────────────────────────────────────────────────

    private void dibujarDrones(Graphics2D g2, int W, int H, int hudH) {
        for (Dron dron : controlador.getEscuadronActual().getActivos()) {
            int x = toScreenX(dron.getPosicionX(), W);
            int y = toScreenY(dron.getAltitud(), H, hudH);

            g2.setColor(C_DRON);
            g2.fillRect(x - 14, y - 5, 28, 10);

            g2.setColor(C_DRON_HELICE);
            g2.fillRect(x - 24, y - 8, 12, 4);
            g2.fillRect(x + 12,  y - 8, 12, 4);

            g2.setColor(C_MISIL);
            g2.fillOval(x - 3, y - 3, 6, 6);
        }
    }

    // ── Misiles ───────────────────────────────────────────────────────────

    private void dibujarMisiles(Graphics2D g2, int W, int H, int hudH) {
        for (Misil misil : controlador.getMisiles()) {
            int x = toScreenX(misil.getPosicionX(), W);
            int y = toScreenY(misil.getAltitud(), H, hudH);

            g2.setColor(C_MISIL);
            g2.fillRect(x - 3, y, 6, 16);

            int[] px = { x - 3, x + 3, x };
            int[] py = { y,     y,     y - 8 };
            g2.fillPolygon(px, py, 3);
        }
    }

    // ── Explosiones ───────────────────────────────────────────────────────

    private void dibujarExplosiones(Graphics2D g2, int W, int H, int hudH) {
        for (ExplosionVisual ev : explosionesVisuales) {
            int x  = toScreenX(ev.posX, W);
            int y  = toScreenY(ev.altitud, H, hudH);
            int r  = ev.radio();
            int ri = r / 2;

            g2.setColor(new Color(C_EXP_EXT.getRed(), C_EXP_EXT.getGreen(),
                    C_EXP_EXT.getBlue(), ev.alpha()));
            g2.fillOval(x - r, y - r, r * 2, r * 2);

            g2.setColor(new Color(C_EXP_CORE.getRed(), C_EXP_CORE.getGreen(),
                    C_EXP_CORE.getBlue(), ev.alpha()));
            g2.fillOval(x - ri, y - ri, ri * 2, ri * 2);
        }
    }

    // ── HUD ───────────────────────────────────────────────────────────────

    private void dibujarHUD(Graphics2D g2, int W, int hudH) {
        Jugador jugador = controlador.getJugador();
        Nivel   nivel   = controlador.getNivelActual();
        Avion   avion   = controlador.getAvion();

        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, 0, W, hudH);

        g2.setFont(new Font("Monospaced", Font.BOLD, 14));
        g2.setColor(C_HUD);

        StringBuilder sb = new StringBuilder("VIDAS: ");
        for (int i = 0; i < jugador.getVidas(); i++) sb.append("\u2665 ");
        g2.drawString(sb.toString(), 10, 20);

        String nivelStr = "NIVEL " + nivel.getNumero();
        g2.drawString(nivelStr, (W - g2.getFontMetrics().stringWidth(nivelStr)) / 2, 20);

        String ptsStr = jugador.getPuntaje() + " PTS";
        g2.drawString(ptsStr, W - g2.getFontMetrics().stringWidth(ptsStr) - 10, 20);

        int barW = 140, barH = 10, barX = 10, barY = 30;
        double pct = (double) avion.getEnergia() / Avion.ENERGIA_MAX;

        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(barX, barY, barW, barH);

        g2.setColor(pct > 0.3 ? C_ENERGIA_OK : C_ENERGIA_LOW);
        g2.fillRect(barX, barY, (int)(barW * pct), barH);

        g2.setColor(C_HUD);
        g2.drawRect(barX, barY, barW, barH);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 10));
        g2.drawString("ENERGIA " + (int)(pct * 100) + "%", barX, barY + barH + 11);
    }

    // ── Pausa ─────────────────────────────────────────────────────────────

    private void dibujarPausa(Graphics2D g2, int W, int H) {
        g2.setColor(new Color(0, 0, 0, 150));
        g2.fillRect(0, 0, W, H);

        g2.setColor(C_HUD);
        g2.setFont(new Font("Monospaced", Font.BOLD, 48));
        String titulo = "PAUSA";
        g2.drawString(titulo, (W - g2.getFontMetrics().stringWidth(titulo)) / 2, H / 2);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 16));
        String ayuda = "ESC para continuar";
        g2.drawString(ayuda, (W - g2.getFontMetrics().stringWidth(ayuda)) / 2, H / 2 + 36);
    }

    // ── Coordenadas ───────────────────────────────────────────────────────

    private int toScreenX(double x, int W) {
        return (int)((x - MUNDO_X_MIN) / (MUNDO_X_MAX - MUNDO_X_MIN) * W);
    }

    private int toScreenY(double altitud, int H, int hudH) {
        double pct = (altitud - MUNDO_ALT_MIN) / (MUNDO_ALT_MAX - MUNDO_ALT_MIN);
        return hudH + (int)((1.0 - pct) * (H - hudH - 10));
    }

    // ── KeyListener ───────────────────────────────────────────────────────

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT,  KeyEvent.VK_A -> keyIzquierda = true;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> keyDerecha   = true;
            case KeyEvent.VK_UP,    KeyEvent.VK_W -> keyArriba    = true;
            case KeyEvent.VK_DOWN,  KeyEvent.VK_S -> keyAbajo     = true;
            case KeyEvent.VK_ESCAPE -> {
                if (!escPresionada) {        // solo en la primera pulsación, no en el auto-repeat
                    escPresionada = true;
                    pausado = !pausado;
                    repaint();
                }
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_LEFT,  KeyEvent.VK_A -> keyIzquierda = false;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> keyDerecha   = false;
            case KeyEvent.VK_UP,    KeyEvent.VK_W -> keyArriba    = false;
            case KeyEvent.VK_DOWN,  KeyEvent.VK_S -> keyAbajo     = false;
            case KeyEvent.VK_ESCAPE -> escPresionada = false;
        }
    }

    @Override public void keyTyped(KeyEvent e) {}

    // ── Helpers ───────────────────────────────────────────────────────────

    private static int[][] generarEstrellas(int n) {
        int[][] s = new int[n][3];
        java.util.Random rng = new java.util.Random(42);
        for (int i = 0; i < n; i++) {
            s[i][0] = rng.nextInt(100);
            s[i][1] = rng.nextInt(100);
            s[i][2] = rng.nextInt(2) + 1;
        }
        return s;
    }

    // ── ExplosionVisual ───────────────────────────────────────────────────

    private static class ExplosionVisual {
        final double posX;
        final double altitud;
        private int frame = 0;
        private static final int DURACION = 20;

        ExplosionVisual(double posX, double altitud) {
            this.posX    = posX;
            this.altitud = altitud;
        }

        boolean avanzar() { return ++frame >= DURACION; }
        int radio()  { return 5 + (int)(frame / (double) DURACION * 35); }
        int alpha()  { return (int)(255 * (1.0 - frame / (double) DURACION)); }
    }
}