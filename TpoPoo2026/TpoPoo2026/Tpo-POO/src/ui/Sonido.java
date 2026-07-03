package ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.Random;

/**
 * Genera y reproduce efectos de sonido sintéticos en tiempo real, sin depender
 * de archivos de audio externos. Cada efecto se arma como un buffer PCM (16 bits,
 * mono, 44.1 kHz) y se reproduce en un hilo daemon para no bloquear el juego.
 *
 * Pertenece al paquete de interfaz (ui): el negocio de la Fase C no conoce el sonido.
 */
public final class Sonido {

    private static final float SAMPLE_RATE = 44100f;

    private Sonido() { }

    /** Estampido grave y corto para las explosiones de los misiles. */
    public static void explosion() {
        reproducirAsync(generarRuidoGrave(320, 0.55));
    }

    /** Arpegio ascendente alegre al superar un nivel. */
    public static void nivelSuperado() {
        reproducirAsync(concatenar(
            generarTono(523.25, 90,  0.4),   // Do5
            generarTono(659.25, 90,  0.4),   // Mi5
            generarTono(783.99, 170, 0.4))); // Sol5
    }

    /** Descenso grave y triste al perder la partida. */
    public static void derrota() {
        reproducirAsync(concatenar(
            generarTono(329.63, 160, 0.45),  // Mi4
            generarTono(261.63, 160, 0.45),  // Do4
            generarTono(196.00, 380, 0.45))); // Sol3
    }

    // ── Síntesis ────────────────────────────────────────────────────────────

    /** Onda senoidal de una frecuencia, con fundido para evitar chasquidos. */
    private static byte[] generarTono(double frecuencia, int duracionMs, double amplitud) {
        int n = (int) (SAMPLE_RATE * duracionMs / 1000);
        byte[] buffer = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            double t   = i / SAMPLE_RATE;
            double env = envolvente(i, n);
            short muestra = (short) (amplitud * env * Short.MAX_VALUE
                                     * Math.sin(2 * Math.PI * frecuencia * t));
            escribir(buffer, i, muestra);
        }
        return buffer;
    }

    /** Ruido blanco filtrado paso-bajo con caída exponencial: un "boom" grave. */
    private static byte[] generarRuidoGrave(int duracionMs, double amplitud) {
        int n = (int) (SAMPLE_RATE * duracionMs / 1000);
        byte[] buffer = new byte[n * 2];
        Random rng = new Random();
        double previo = 0;
        double alpha  = 0.04;                 // cuanto más bajo, más grave
        for (int i = 0; i < n; i++) {
            double blanco   = rng.nextDouble() * 2 - 1;
            previo += alpha * (blanco - previo);  // filtro paso-bajo de un polo
            double decay = Math.exp(-3.5 * i / n);
            short muestra = (short) (amplitud * decay * previo * 6 * Short.MAX_VALUE);
            escribir(buffer, i, muestra);
        }
        return buffer;
    }

    /** Fundido lineal de entrada/salida (~5 ms) para que no "chasquee". */
    private static double envolvente(int i, int n) {
        int fade = (int) (SAMPLE_RATE * 0.005);
        if (fade < 1) fade = 1;
        if (i < fade)       return (double) i / fade;
        if (i > n - fade)   return (double) (n - i) / fade;
        return 1.0;
    }

    private static void escribir(byte[] buffer, int i, short muestra) {
        buffer[2 * i]     = (byte) (muestra & 0xff);          // byte bajo (little-endian)
        buffer[2 * i + 1] = (byte) ((muestra >> 8) & 0xff);   // byte alto
    }

    private static byte[] concatenar(byte[]... partes) {
        int total = 0;
        for (byte[] p : partes) total += p.length;
        byte[] salida = new byte[total];
        int pos = 0;
        for (byte[] p : partes) {
            System.arraycopy(p, 0, salida, pos, p.length);
            pos += p.length;
        }
        return salida;
    }

    // ── Reproducción ─────────────────────────────────────────────────────────

    private static void reproducirAsync(byte[] datos) {
        Thread hilo = new Thread(() -> {
            AudioFormat formato = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
            try (SourceDataLine linea = AudioSystem.getSourceDataLine(formato)) {
                linea.open(formato);
                linea.start();
                linea.write(datos, 0, datos.length);
                linea.drain();
            } catch (Exception e) {
                // Sin audio disponible: el juego sigue sin sonido.
            }
        }, "sonido");
        hilo.setDaemon(true);
        hilo.start();
    }
}
