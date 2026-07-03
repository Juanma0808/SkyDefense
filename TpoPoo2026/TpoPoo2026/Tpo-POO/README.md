# Sky Defense - Fase C

Videojuego de defensa aerea. Esta entrega corresponde a la **Fase C**: codigo del
negocio funcionando con controlador y test.

## Estructura

Todo el codigo esta en `src/`:

| Clase | Responsabilidad |
|---|---|
| `Direccion` | Enum: IZQUIERDA / DERECHA |
| `Avion` | Avion del jugador. Se mueve y cambia de altitud entre 1000 y 5000 m, recibe daño |
| `Jugador` | Puntaje y vidas. Vida extra cada 1000 puntos |
| `Nivel` | Numero de nivel y dificultad. Cada nivel sube velocidades un 15% |
| `Dron` | Dron enemigo. Cruza la pantalla desde un extremo aleatorio y lanza misiles |
| `Escuadron` | Grupo de 10 drones, con maximo 4 activos simultaneamente |
| `Misil` | Cae en linea recta y detona a una altitud aleatoria (1200-4500 m) |
| `Explosion` | Calcula daño y puntaje segun la distancia al avion |
| `ControladorJuego` | Controla movimiento, disparos, misiles y colisiones |
| `Juego` | Orquesta el juego: inicia, actualiza y avanza de nivel |
| `Main` | Interfaz de consola para probar el negocio |
| `TestJuego` | Tests del negocio (sin frameworks externos) |

## Reglas implementadas (segun consigna)

- El avion se desplaza izquierda/derecha y varia su altitud entre 1000 y 5000 m.
- Los misiles no tienen guia: descienden en linea recta desde el dron.
- Cada misil detona a una altitud aleatoria entre 1200 y 4500 m.
- Escuadrones de 10 drones; nunca mas de 4 activos a la vez.
- Cada dron comienza desde un extremo aleatorio de la pantalla.
- Al sobrevivir a todo el escuadron se avanza de nivel.
- Cada nivel incrementa velocidades y frecuencia un 15%.
- Daño segun distancia de la explosion:
  - > 150 m: 40 puntos, sin daño.
  - 80-150 m: 20 puntos, pierde 20% de energia.
  - 20-80 m: 0 puntos, pierde 40% de energia.
  - < 20 m: pierde una vida.
- Superar un nivel otorga 300 puntos.
- Alcanzar 1000 puntos otorga una vida extra.

## Como compilar y ejecutar

```bash
javac -d out src/*.java

# Jugar por consola
java -cp out Main

# Correr los tests
java -cp out TestJuego
```
