[Русский](../README.md) | [English](README.en.md) | [Қазақша](README.kk.md) | **Español**

# FokendLegendaryWepons

![Paper 1.21.11](https://img.shields.io/badge/Paper-1.21.11-blue)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![All Rights Reserved](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

Plugin de armas y artefactos legendarios para **Paper 1.21.11**, creado para **Svekla SMP**. Incluye **13 legendarias únicas** (un solo crafteo por servidor), **3 núcleos de mejora de encantamientos** para el yunque, recarga en caliente del balance mediante `config.yml`, interruptor de emergencia (kill-switch) y protecciones contra duplicación y pérdida de objetos.

---

## Artefactos legendarios

| N.º | Objeto | Resumen de mecánicas |
|---|---|---|
| 1 | **Espada de Ra «Helios»** | Clic derecho invoca un maniquí solar durante 45s (CD 60s). Los golpes al maniquí reflejan el daño a todos los enemigos en un radio de 10 bloques. |
| 2 | **Búmeran del Caos** | Clic derecho lanza un búmeran que rebota de 3 a 10 veces (CD 8s). Su daño aumenta con cada rebote antes de regresar al dueño. |
| 3 | **Yelmo del Guardián** | Al equiparlo: ceguera para el portador, resplandor en entidades cercanas (15 bloques), neutralidad de Wardens y +3 corazones. Clic derecho con mano vacía / `Shift+F` dispara un rayo sónico de 32 bloques (CD 10s). |
| 4 | **Espada de los Gemelos** | Clic derecho invoca un clon espectral durante 30s (CD 30s) que imita tus ataques (+4 de daño). Pasiva: 25% de probabilidad de golpe adicional. |
| 5 | **Imán «Polo de Gravedad»** | Clic derecho atrae enemigos hacia el punto de mira; `Shift+Clic derecho` repele enemigos y refleja proyectiles (CD 5s). |
| 6 | **Reloj de la Eternidad «Cronosfera»** | El primer golpe graba 10 segundos del historial del objetivo y luego lo congela; desplaza la rueda para elegir un fotograma y haz clic derecho para restaurar su posición y vida (CD 180s). |
| 7 | **Lanza de Escarcha «Glacius»** | Clic derecho lanza una ola de hielo y púas (radio de 15 bloques, CD 75s). Los golpes cuerpo a cuerpo congelan al objetivo (CD 6s). |
| 8 | **Máscara del Caos** | Al equiparla cobra vida («Máscara Feliz»), otorgando bonificaciones pasivas, carrera cargada al agacharse y levitación. `Shift+Clic derecho` golpea el suelo en área con el martillo (CD 300s). |
| 9 | **Thompson Dobles** | Clic derecho dispara balas explosivas (5 de daño en área de 2 bloques, CD 0.25s, consume 10 de durabilidad por disparo). |
| 10 | **Arco de Almas** | Matar a un jugador captura su alma (hasta 5 almas) y potencia los disparos; `Shift+Clic izquierdo` consume un alma (+4 corazones). Se puede revivir con `/revive <jugador>` por 5 corazones. |
| 11 | **Cuaderno de la Muerte** | Escribe el nombre del objetivo (y un retraso opcional en ticks) en el libro para eliminarlo dentro de un radio de 30 bloques. |
| 12 | **Balanza del Destino** | `Shift+Clic derecho` prepara el Juicio Supremo (×2 al próximo golpe); clic derecho lanza un 50/50 entre piedad o un Rayo del Destino temporal. |
| 13 | **Yelmo del Devorador** | `CARVED_PUMPKIN` con atributos de armadura de yelmo de netherita (`CMD 30005`). **Hambre:** matar mobs cura 1 corazón, pero el hambre se agota 2× más rápido. **Devorar:** al recibir daño no letal consume 1 objeto válido del inventario principal (CD 5s): comida → Saturación II (15s), arma de diamante o superior → Fuerza III (5s), armadura de diamante o superior → Resistencia III (5s). |

---

## Núcleos de encantamiento (yunque)

Los núcleos se usan en recetas legendarias y para subir encantamientos por encima del límite vanilla en el yunque (equipo + núcleo):

| Núcleo | Probabilidad | Al fallar |
|---|---|---|
| **Núcleo de Impulso** (`cb_orange`) | 10% | Reduce el 80% de la durabilidad restante (puede romper el objeto) |
| **Núcleo del Ciclo Eterno** (`cb_purple`) | 15% | Reduce el 80% de la durabilidad restante |
| **Núcleo de Singularidad** (`cb_green`) | 17% | Reduce el 80% de la durabilidad restante |

La tirada se realiza únicamente al retirar el resultado del yunque, evitando abusos con la vista previa.

---

## Protecciones y seguridad

- **Un crafteo por servidor:** los crafteos únicos se guardan en `souls.yml` entre reinicios; el bloque `Crafter` está bloqueado.
- **Protección de objetos:** los artefactos no se pueden colocar como bloques, destruir en el suelo, dispensar (yelmos de calabaza), usar en afiladora, mesa de herrería ni yunque normal; al morir en el vacío se rescatan en tierra firme cercana.
- **Anti-abuso y concurrencia:** los tiempos de recarga persisten al reconectarse, el chat asíncrono no toca entidades fuera del hilo principal y las claves PDC antiguas migran automáticamente.

---

## Requisitos e instalación

- **Plataforma:** Paper `1.21.11` (`api-version: 1.21`)
- **Java:** 21

1. Descarga el archivo `.jar` desde [Releases](https://github.com/Fokend/FokendLegendaryWepons/releases/latest) o compila desde el código fuente.
2. Coloca el `.jar` en la carpeta `plugins/` y reinicia el servidor.
3. Ajusta `plugins/FokendLegendaryWepons/config.yml` si lo deseas y ejecuta `/legendary reload`.

---

## Comandos y permisos

| Comando | Permiso | Descripción |
|---|---|---|
| `/legendary <id>` / `/legendary give <jugador> <id> [cant]` | `legendary.admin` | Entregar un objeto legendario o núcleo |
| `/legendary reload` | `legendary.admin` | Recargar `config.yml` sin reiniciar |
| `/legendary disable <nombre>` / `enable <nombre>` / `disabled` | `legendary.admin` | Desactivar o reactivar una habilidad (persiste entre reinicios) |
| `/legendary fix` | `legendary.admin` | Restablecer estados bloqueados (congelación, levitación, velocidad) |
| `/legendary clearsouls` | `legendary.admin` | Reiniciar los estados del Arco de Almas |
| `/legendary resetcrafts` | `legendary.admin` | Reiniciar los límites de crafteo único |
| `/revive <jugador>` | — | Revivir a un jugador sin alma (cuesta 5 corazones) |

---

## Compilación y pruebas

```bash
gradle build
```

El `.jar` compilado se genera en `build/libs/`. Incluye pruebas unitarias con **JUnit + MockBukkit** (`gradle test`) y pruebas de integración en `integration-test/`.

---

## Licencia y autor

© 2026 **Fokend**. [Todos los derechos reservados](../LICENSE).  
El uso, la copia, la modificación y la distribución requieren permiso escrito del autor. La distribución con otro nombre dará lugar a acciones legales.  
Autor: **Fokend**.
