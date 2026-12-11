# Grimoria

Mod de magia para Minecraft: varitas, doce hechizos, un altar arcano, rituales, criaturas, torres en ruinas y un jefe. Funciona en un jugador y en servidores pequeños, y hay que instalarlo en el cliente y en el servidor.

Magic mod for Minecraft: wands, twelve spells, an arcane altar, rituals, creatures, ruined towers and a boss. Works in singleplayer and small servers; install it on both client and server.

## Contenido

- **Maná** por jugador, con regeneración continua, barra en pantalla y servidor autoritativo.
- **Varitas:** Varita de aprendiz (2 hechizos), Varita de adepto (4), Bastón maestro (6) y Cetro del archimago (8). Cada nivel baja el coste de maná y el enfriamiento y aumenta la potencia.
- **Doce hechizos:** Dardo de fuego, Nova de escarcha, Salto arcano, Remedio, Ráfaga, Égida, Rayo en cadena, Drenaje vital, Raíces, Paso de pluma, Imán y Familiar.
- **Tomos de hechizo:** se encuentran en cofres de estructuras o se fabrican. Se estudian en el altar arcano para aprender el hechizo.
- **Altar arcano:** estudia tomos e imbuye hechizos en tus varitas.
- **Rituales:** pon ofrendas en pedestales alrededor del altar para cambiar el clima, pasar la noche, atraer fuegos fatuos, hacer crecer cultivos o mejorar una túnica.
- **Núcleos de varita:** brasa, cristal, viento y tiempo. Cada uno da una ventaja y cobra un precio.
- **Grimorio:** libro guía ilustrado con recetas, hechizos y criaturas. Se entrega al entrar por primera vez.
- **Criaturas:** fuegos fatuos, hechiceros renegados y el Guardián del Grimorio.
- **Torres en ruinas:** con altar, cofre de tomos y obelisco de maná.
- **Túnicas de mago:** más maná máximo y más regeneración; el conjunto completo abarata los hechizos.
- **Alquimia:** cultiva flor lunar y prepara elixires de maná.
- **Recursos y bloques:** mena de éter, fragmento de éter, polvo arcano, ladrillos arcanos, lámpara y bloque de éter, y obelisco de maná.
- **Dominio:** cada hechizo mejora con el uso hasta el nivel 3 (más potencia, menos coste).
- **Logros** propios y textos en español e inglés.

## Cómo se juega

1. Lee el Grimorio con clic derecho.
2. Mina mena de éter con un pico de hierro o mejor, bajo tierra (por debajo de la altura 30).
3. Fabrica el altar arcano (fragmento de éter, polvo arcano y obsidiana) y una varita.
4. Consigue tomos en torres en ruinas, en cofres de estructuras o fabricándolos con un libro, dos polvos arcanos y un ingrediente.
5. En el altar, estudia el tomo e imbuye el hechizo en la varita.
6. Clic derecho lanza el hechizo elegido. La tecla R, o agachado y clic derecho, cambia de hechizo.
7. Cuando estés preparado, usa un sello arcano sobre un altar al aire libre para despertar al Guardián.

## Rituales

Fabrica cuatro pedestales arcanos y ponlos a dos bloques del altar: norte, sur, este y oeste. Deja una ofrenda en cada uno y toca el altar con tu varita. No te alejes mientras dura.

| Ritual | Ofrendas | Maná | Efecto |
| --- | --- | --- | --- |
| Del cielo | Fragmento de éter, polvo arcano, saco de tinta, pluma | 40 | Llama a la lluvia o la despeja |
| Del alba | Flor lunar, fragmento de éter, polvo de piedra luminosa, reloj | 60 | De noche, adelanta hasta el amanecer |
| De llamada | Dos polvos arcanos, flor lunar, polvo de piedra luminosa | 40 | Atrae tres fuegos fatuos |
| De cosecha | Flor lunar, bloque de hueso, semillas de trigo, polvo arcano | 50 | Hace crecer los cultivos cercanos |
| De urdimbre | Bloque de éter, polvo arcano, esencia de fuego fatuo y una prenda de mago | 70 | La prenda pasa a dar 40 de maná máximo |

El maná y las ofrendas solo se gastan si el ritual termina.

## Núcleos de varita

Se ponen en la ranura bajo la varita, en el altar.

| Núcleo | Ventaja | Precio |
| --- | --- | --- |
| De brasa | +25% de potencia | +15% de coste |
| De cristal | -25% de coste | -10% de potencia |
| De viento | +40% de alcance y radio | +10% de enfriamiento |
| De tiempo | -30% de enfriamiento | +10% de coste |

## Configuración

El archivo `config/grimoria.json` se crea al primer arranque. Las claves que falten se añaden sin tocar tus valores.

| Clave | Por defecto | Efecto |
| --- | --- | --- |
| `mana.max` | 100 | Maná máximo |
| `mana.regenPerTick` | 0.1 | Maná que se regenera por tick |
| `spellsDamagePlayers` | false | Permite que los hechizos dañen a otros jugadores |
| `giveGuideOnFirstJoin` | true | Entrega el Grimorio al entrar por primera vez |
| `tomeLootChance` | 0.12 | Probabilidad de tomo en cada cofre de estructura |
| `spells.<id>` | ver archivo | `manaCost`, `cooldownTicks`, `power` y `range` de cada hechizo |
| `rituals.<id>` | ver archivo | `enabled`, `manaCost` y los valores propios de cada ritual |
| `cores.<id>` | ver archivo | Multiplicadores `power`, `cost`, `range` y `cooldown` de cada núcleo |
| `robes.upgradedMana` | 40 | Maná máximo de una prenda urdida |
| `robes.upgradedRegenPerTick` | 0.04 | Regeneración de una prenda urdida |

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

En 1.16.5 cambian algunas recetas, porque faltan materiales de versiones posteriores: la varita de aprendiz usa cuarzo, el Grimorio usa fragmento de éter y el tomo de Rayo en cadena usa polvo de piedra luminosa.

## Compilar

La raíz compila 1.21.1 y requiere JDK 21. Las demás versiones son proyectos independientes en `versions/<versión>/`.

```
./gradlew build
```

Los jars quedan en `fabric/build/libs`, `forge/build/libs` y `neoforge/build/libs`.

## Licencia

MIT.
