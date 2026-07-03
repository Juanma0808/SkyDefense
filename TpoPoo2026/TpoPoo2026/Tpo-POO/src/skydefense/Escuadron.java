package skydefense;

import java.util.ArrayList;
import java.util.List;

/**
 * Escuadrón compuesto por exactamente 10 drones (composición).
 * Nunca puede haber más de 4 drones activos simultáneamente.
 */
public class Escuadron {

    public static final int MAX_ACTIVOS = 4;

    private final List<Dron> pendientes;
    private List<Dron>       activos;

    public Escuadron(int cantidadDrones, double multiplicadorDron, double multiplicadorMisil) {
        pendientes = new ArrayList<>();
        activos    = new ArrayList<>();
        for (int i = 0; i < cantidadDrones; i++) {
            pendientes.add(new Dron(i + 1, multiplicadorDron, multiplicadorMisil));
        }
    }

    public void desplegarDrones() {
        while (activos.size() < MAX_ACTIVOS && !pendientes.isEmpty()) {
            Dron dron = pendientes.remove(0);
            dron.activarDron();
            activos.add(dron);
        }
    }

    public void actualizar() {
        List<Dron> siguenActivos = new ArrayList<>();
        for (Dron dron : activos) {
            if (dron.completoRecorrido()) {
                dron.desactivar();
            } else {
                siguenActivos.add(dron);
            }
        }
        activos = siguenActivos;
        desplegarDrones();
    }

    public boolean escuadronCompletado() {
        return pendientes.isEmpty() && activos.isEmpty();
    }

    public List<Dron> getActivos() { return activos; }
}
