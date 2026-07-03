package ui;

import javax.swing.*;
import java.awt.*;

public class PantallaFin extends JPanel {

    private static final Color C_FONDO    = new Color(8,   8,  24);
    private static final Color C_VICTORIA = new Color(80,  220, 120);
    private static final Color C_DERROTA  = new Color(255,  60,  60);
    private static final Color C_SUBTIT   = new Color(200, 230, 255);
    private static final Color C_BTN_BG   = new Color(40,  100, 200);
    private static final Color C_BTN_FG   = Color.WHITE;

    private static final int[][] ESTRELLAS = generarEstrellas(80);

    private boolean victoria;
    private int     puntajeFinal;
    private final JLabel lblPuntaje;

    @Override
    public Dimension getPreferredSize() { return new Dimension(900, 650); }

    public PantallaFin(Runnable onVolver) {
        setLayout(new GridBagLayout());
        setBackground(C_FONDO);
        setOpaque(true);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        // Espacio bajo el título pintado en paintComponent
        contenido.add(Box.createVerticalStrut(220));

        lblPuntaje = new JLabel("PUNTAJE FINAL:  0");
        lblPuntaje.setFont(new Font("Monospaced", Font.BOLD, 22));
        lblPuntaje.setForeground(C_SUBTIT);
        lblPuntaje.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(lblPuntaje);

        contenido.add(Box.createVerticalStrut(30));

        JButton btnVolver = new JButton("↩   VOLVER AL MENÚ");
        btnVolver.setFont(new Font("Monospaced", Font.BOLD, 16));
        btnVolver.setBackground(C_BTN_BG);
        btnVolver.setForeground(C_BTN_FG);
        btnVolver.setFocusPainted(false);
        btnVolver.setBorderPainted(false);
        btnVolver.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnVolver.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnVolver.setMaximumSize(new Dimension(280, 50));
        btnVolver.addActionListener(e -> onVolver.run());
        contenido.add(btnVolver);

        add(contenido);
    }

    public void actualizar(boolean victoria, int puntaje) {
        this.victoria     = victoria;
        this.puntajeFinal = puntaje;
        lblPuntaje.setText("PUNTAJE FINAL:  " + puntaje);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fondo
        g2.setColor(C_FONDO);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(200, 200, 220));
        for (int[] s : ESTRELLAS) {
            g2.fillRect(s[0] * getWidth() / 100, s[1] * getHeight() / 100, s[2], s[2]);
        }

        // Título
        String titulo = victoria ? "¡VICTORIA!" : "GAME OVER";
        g2.setFont(new Font("Monospaced", Font.BOLD, 52));
        g2.setColor(victoria ? C_VICTORIA : C_DERROTA);
        int tw = g2.getFontMetrics().stringWidth(titulo);
        g2.drawString(titulo, (getWidth() - tw) / 2, 130);

        // Subtítulo
        String sub = victoria
            ? "Has completado el juego, maestro piloto"
            : "Tu avión fue destruido";
        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(C_SUBTIT);
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, (getWidth() - sw) / 2, 162);
    }

    private static int[][] generarEstrellas(int n) {
        int[][] s = new int[n][3];
        java.util.Random rng = new java.util.Random(77);
        for (int i = 0; i < n; i++) {
            s[i][0] = rng.nextInt(100);
            s[i][1] = rng.nextInt(100);
            s[i][2] = rng.nextInt(2) + 1;
        }
        return s;
    }
}
