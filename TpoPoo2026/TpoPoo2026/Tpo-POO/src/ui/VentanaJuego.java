package ui;

import skydefense.ControladorJuego;

import javax.swing.*;
import java.awt.*;

/**
 * Ventana principal del juego. Maneja las tres pantallas con CardLayout:
 * MENU → JUEGO → FIN → MENU
 */
public class VentanaJuego extends JFrame {

    private static final String PANTALLA_MENU  = "MENU";
    private static final String PANTALLA_JUEGO = "JUEGO";
    private static final String PANTALLA_FIN   = "FIN";

    private final CardLayout   cardLayout;
    private final JPanel       contenedor;
    private final PantallaMenu pantallaMenu;
    private final PantallaFin  pantallaFin;

    private ControladorJuego controlador;
    private PanelJuego       panelJuegoActual;

    public VentanaJuego() {
        setTitle("Sky Defense");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        cardLayout = new CardLayout();
        contenedor = new JPanel(cardLayout);

        pantallaMenu = new PantallaMenu(this::iniciarJuego);
        pantallaFin  = new PantallaFin(this::volverAlMenu);

        contenedor.add(pantallaMenu, PANTALLA_MENU);
        contenedor.add(pantallaFin,  PANTALLA_FIN);

        add(contenedor);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);

        cardLayout.show(contenedor, PANTALLA_MENU);
    }

    // ── Navegación ────────────────────────────────────────────────────────

    private void iniciarJuego(int nivelInicial) {
        if (panelJuegoActual != null) {
            panelJuegoActual.detener();
            contenedor.remove(panelJuegoActual);
        }

        controlador      = new ControladorJuego();
        panelJuegoActual = crearPanelJuego();
        contenedor.add(panelJuegoActual, PANTALLA_JUEGO);
        contenedor.revalidate();

        cardLayout.show(contenedor, PANTALLA_JUEGO);
        panelJuegoActual.requestFocusInWindow();
        panelJuegoActual.iniciar(nivelInicial);
    }

    private PanelJuego crearPanelJuego() {
        PanelJuego panel = new PanelJuego(controlador);

        Timer checker = new Timer(500, e -> {
            if (controlador.juegoTerminado()) {
                panel.detener();
                ((Timer) e.getSource()).stop();
                mostrarFin();
            }
        });
        checker.start();

        return panel;
    }

    private void mostrarFin() {
        boolean victoria = controlador.victoriaAlcanzada();
        int puntaje = controlador.getJugador().getPuntaje();
        pantallaFin.actualizar(victoria, puntaje);
        if (!victoria) Sonido.derrota();
        cardLayout.show(contenedor, PANTALLA_FIN);
    }

    private void volverAlMenu() {
        cardLayout.show(contenedor, PANTALLA_MENU);
    }

    // ── Entry point ───────────────────────────────────────────────────────

    public static void main(String[] args) {
        SwingUtilities.invokeLater(VentanaJuego::new);
    }
}
