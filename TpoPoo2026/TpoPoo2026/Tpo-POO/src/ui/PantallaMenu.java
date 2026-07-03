package ui;

import skydefense.ControladorJuego;

import javax.swing.*;
import java.awt.*;
import java.util.function.IntConsumer;

public class PantallaMenu extends JPanel {

    private static final Color C_FONDO  = new Color(8,   8,  24);
    private static final Color C_TITULO = new Color(80,  160, 255);
    private static final Color C_SUBTIT = new Color(200, 230, 255);
    private static final Color C_BTN_BG = new Color(40,  100, 200);
    private static final Color C_BTN_FG = Color.WHITE;
    private static final Color C_TECLAS = new Color(140, 160, 200);

    private static final int[][] ESTRELLAS = generarEstrellas(80);

    private int nivelSeleccionado = 1;

    @Override
    public Dimension getPreferredSize() { return new Dimension(900, 650); }

    public PantallaMenu(IntConsumer onPlay) {
        setLayout(new GridBagLayout());
        setBackground(C_FONDO);
        setOpaque(true);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setOpaque(false);

        contenido.add(Box.createVerticalStrut(200));

        // Instrucciones de controles
        String[][] controles = {
            { "←  →  A  D", "Mover horizontalmente" },
            { "↑  ↓  W  S", "Cambiar altitud"       }
        };
        for (String[] fila : controles) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.CENTER, 16, 2));
            row.setOpaque(false);
            JLabel tecla = new JLabel(fila[0]);
            tecla.setFont(new Font("Monospaced", Font.BOLD, 14));
            tecla.setForeground(C_BTN_BG);
            JLabel desc = new JLabel(fila[1]);
            desc.setFont(new Font("Monospaced", Font.PLAIN, 14));
            desc.setForeground(C_TECLAS);
            row.add(tecla);
            row.add(desc);
            contenido.add(row);
        }

        contenido.add(Box.createVerticalStrut(24));

        // Selector de nivel
        JLabel lblNivelTitulo = new JLabel("NIVEL DE INICIO");
        lblNivelTitulo.setFont(new Font("Monospaced", Font.PLAIN, 12));
        lblNivelTitulo.setForeground(C_TECLAS);
        lblNivelTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(lblNivelTitulo);

        contenido.add(Box.createVerticalStrut(6));

        JPanel selectorRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        selectorRow.setOpaque(false);

        JButton btnMenos = crearBotonSelector("-");
        JLabel  lblNivel = new JLabel("1");
        lblNivel.setFont(new Font("Monospaced", Font.BOLD, 22));
        lblNivel.setForeground(Color.WHITE);
        lblNivel.setPreferredSize(new Dimension(30, 30));
        lblNivel.setHorizontalAlignment(SwingConstants.CENTER);
        JButton btnMas = crearBotonSelector("+");

        btnMenos.addActionListener(e -> {
            if (nivelSeleccionado > 1) {
                nivelSeleccionado--;
                lblNivel.setText(String.valueOf(nivelSeleccionado));
            }
        });
        btnMas.addActionListener(e -> {
            if (nivelSeleccionado < ControladorJuego.NIVELES_PARA_GANAR) {
                nivelSeleccionado++;
                lblNivel.setText(String.valueOf(nivelSeleccionado));
            }
        });

        selectorRow.add(btnMenos);
        selectorRow.add(lblNivel);
        selectorRow.add(btnMas);
        contenido.add(selectorRow);

        contenido.add(Box.createVerticalStrut(20));

        // Botón Play
        JButton btnPlay = new JButton("▶   JUGAR");
        btnPlay.setFont(new Font("Monospaced", Font.BOLD, 18));
        btnPlay.setBackground(C_BTN_BG);
        btnPlay.setForeground(C_BTN_FG);
        btnPlay.setFocusPainted(false);
        btnPlay.setBorderPainted(false);
        btnPlay.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPlay.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnPlay.setMaximumSize(new Dimension(200, 50));
        btnPlay.addActionListener(e -> onPlay.accept(nivelSeleccionado));
        contenido.add(btnPlay);

        add(contenido);
    }

    private JButton crearBotonSelector(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Monospaced", Font.BOLD, 18));
        btn.setBackground(new Color(30, 60, 130));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(0, 0, 0, 0));   // sin margen interno: el +/- no se trunca a "..."
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setPreferredSize(new Dimension(38, 32));
        return btn;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(C_FONDO);
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.setColor(new Color(200, 200, 220));
        for (int[] s : ESTRELLAS) {
            g2.fillRect(s[0] * getWidth() / 100, s[1] * getHeight() / 100, s[2], s[2]);
        }

        g2.setFont(new Font("Monospaced", Font.BOLD, 52));
        g2.setColor(C_TITULO);
        String titulo = "SKY DEFENSE";
        int tw = g2.getFontMetrics().stringWidth(titulo);
        g2.drawString(titulo, (getWidth() - tw) / 2, 110);

        g2.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2.setColor(C_SUBTIT);
        String sub = "Esquivá los misiles enemigos y sobreviví";
        int sw = g2.getFontMetrics().stringWidth(sub);
        g2.drawString(sub, (getWidth() - sw) / 2, 140);
    }

    private static int[][] generarEstrellas(int n) {
        int[][] s = new int[n][3];
        java.util.Random rng = new java.util.Random(99);
        for (int i = 0; i < n; i++) {
            s[i][0] = rng.nextInt(100);
            s[i][1] = rng.nextInt(100);
            s[i][2] = rng.nextInt(2) + 1;
        }
        return s;
    }
}
