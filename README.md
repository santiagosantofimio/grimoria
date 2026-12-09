# Grimoria

Mod de magia para Minecraft: varitas, hechizos, un altar arcano y recursos propios. Funciona en un jugador y en servidores pequeños, y hay que instalarlo en el cliente y en el servidor.

Magic mod for Minecraft: wands, spells, an arcane altar and custom resources. Works in singleplayer and small servers; install it on both client and server.

## Contenido

- **Maná** por jugador, con regeneración continua, barra en pantalla y servidor autoritativo.
- **Varitas:** Varita de aprendiz (2 hechizos), Varita de adepto (4) y Bastón maestro (6). Cada nivel baja el coste de maná y el enfriamiento y aumenta la potencia.
- **Seis hechizos:** Dardo de fuego, Nova de escarcha, Salto arcano, Remedio, Ráfaga y Égida.
- **Tomos de hechizo:** se encuentran en cofres de estructuras. Se estudian en el altar arcano para aprender el hechizo.
- **Altar arcano:** estudia tomos e imbuye hechizos en tus varitas.
- **Recursos:** mena de éter (y variante en pizarra profunda), fragmento de éter y polvo arcano.
- **Dominio:** cada hechizo mejora con el uso hasta el nivel 3 (más potencia, menos coste).
- **Logros** propios y textos en español e inglés.

## Cómo se juega

1. Mina mena de éter con un pico de hierro o mejor, entre las alturas -60 y 30.
2. Fabrica el altar arcano (fragmento de éter, polvo arcano y obsidiana) y una varita.
3. Encuentra tomos en mazmorras, minas abandonadas, templos, bibliotecas de fortaleza, mansiones, ciudades del End y ciudades antiguas.
4. En el altar, estudia el tomo e imbuye el hechizo en la varita.
5. Clic derecho lanza el hechizo elegido. Agachado y clic derecho cambia de hechizo.

## Configuración

El archivo `config/grimoria.json` se crea al primer arranque. Las claves que falten se añaden sin tocar tus valores.

| Clave | Por defecto | Efecto |
| --- | --- | --- |
| `mana.max` | 100 | Maná máximo |
| `mana.regenPerTick` | 0.1 | Maná que se regenera por tick |
| `spellsDamagePlayers` | false | Permite que los hechizos dañen a otros jugadores |
| `tomeLootChance` | 0.12 | Probabilidad de tomo en cada cofre de estructura |
| `spells.<id>` | ver archivo | `manaCost`, `cooldownTicks`, `power` y `range` de cada hechizo |

Ningún hechizo rompe bloques ni deja fuego permanente.

## Comandos

Requieren permiso de operador.

- `/grimoria reload` recarga la configuración.
- `/grimoria learn <jugadores> <hechizo>` enseña un hechizo.
- `/grimoria forget <jugadores> <hechizo>` lo olvida.

## Instalación

Un jar por versión de Minecraft y por cargador. Con Fabric hace falta Fabric API.

| Minecraft | Cargadores |
| --- | --- |
| 26.3, 26.1.2, 1.21.11, 1.21.1 | Fabric, Forge, NeoForge |
| 1.20.1, 1.18.2, 1.16.5 | Fabric, Forge |

## Compilar

La raíz compila 1.21.1 y requiere JDK 21. Las demás versiones son proyectos independientes en `versions/<versión>/`.

```
./gradlew build
```

Los jars quedan en `fabric/build/libs`, `forge/build/libs` y `neoforge/build/libs`.

## Licencia

MIT.
