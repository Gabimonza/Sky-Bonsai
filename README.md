# Sky Bonsai

Sky Bonsai es un mod para NeoForge que permite cultivar recursos mediante árboles bonsái. Cada tipo de recurso tiene su propio retoño, bellotas, madera, hojas, ámbar y resina.

copila con 
```text
gradle clean build --no-daemon --console=plain
```

## Información del proyecto

- **ID del mod:** `skybonsai`
- **Versión estable:** `1.2.7`
- **Minecraft:** `26.1.2`
- **NeoForge:** `26.1.2.126`
- **Java:** 25
- **Loader de construcción:** NeoForge ModDev

La versión estable de referencia se conserva en:

```text
versiones/skybonsai-1.2.7.jar
```

## Características principales

### Macetas bonsái

El mod incluye dos macetas:

- `skybonsai:bonsai_pot`: maceta manual.
- `skybonsai:hopping_bonsai_pot`: maceta con salida automática de objetos.

Una maceta puede almacenar un sustrato, un retoño y un buffer interno de seis ranuras para objetos pendientes de exportar. Cuando tiene sustrato y retoño, el crecimiento avanza automáticamente. El ciclo base es de **600 ticks**, aproximadamente 30 segundos.

La maceta manual puede cosecharse para obtener los drops del árbol. La maceta con tolva intenta enviar los objetos al bloque situado debajo y guarda temporalmente los objetos que no pueda insertar.

### Árboles de recursos

Los tipos incluidos son:

- Hierro
- Oro
- Lapislázuli
- Redstone
- Diamante
- Carbón
- Cobre
- Esmeralda
- Netherita
- Cuarzo
- Piedra luminosa
- Obsidiana
- Netherrack

Cada tipo tiene recursos registrados con el patrón `<tipo>_<recurso>`:

- `<tipo>_sapling`
- `<tipo>_leaves`
- `<tipo>_log`
- `<tipo>_amber`
- `<tipo>_acorn`
- `<tipo>_acorn_roasted`
- `<tipo>_resin`

Los retoños guardan mediante datos personalizados el identificador del mineral que representan y su color asociado. Esto permite distinguirlos en el sistema de drops y en las integraciones.

### Drops y procesamiento

Las recetas existentes cubren:

- Creación de retoños.
- Creación de retoños a partir de menas.
- Procesamiento de bellotas mediante horno y ahumador.
- Creación de ámbar.
- Conversión de troncos a tablones.
- Recetas de compatibilidad para minerales de otros mods.

Las bellotas crudas son comestibles y las bellotas tostadas proporcionan mejores valores de nutrición y saturación.

## Fluidos y calderos

El mod registra un fluido de resina para cada tipo de árbol:

- `skybonsai:iron_resin`
- `skybonsai:gold_resin`
- `skybonsai:lapis_resin`
- `skybonsai:redstone_resin`
- `skybonsai:diamond_resin`
- `skybonsai:coal_resin`
- `skybonsai:copper_resin`
- `skybonsai:emerald_resin`
- `skybonsai:netherite_resin`
- `skybonsai:quartz_resin`
- `skybonsai:glowstone_resin`
- `skybonsai:obsidian_resin`
- `skybonsai:netherrack_resin`

También existe un fluido propio de leche:

- `skybonsai:milk`

Cada fluido dispone de sus variantes fuente y fluida, bloque de fluido y soporte para cubos. Las resinas tienen cubos con el patrón `<tipo>_resin_bucket`.

### Crear resina líquida

1. Coloca un caldero sobre fuego normal o fuego de almas.
2. Usa un cubo de leche en el caldero.
3. Con el caldero lleno y el fuego debajo, usa el ingrediente refinado correspondiente al recurso.
4. El caldero se convierte en el caldero de resina correspondiente y conserva el recipiente.

Ejemplos de ingredientes:

- Lingote de hierro → resina de hierro.
- Lingote de oro → resina de oro.
- Lapislázuli → resina de lapislázuli.
- Redstone → resina de redstone.
- Diamante → resina de diamante.
- Esmeralda → resina de esmeralda.
- Lingote de netherita → resina de netherita.

El cubo de leche se consume y devuelve un cubo vacío. El ingrediente utilizado para crear la resina también se consume.

### Calderos personalizados

La leche y cada resina tienen un caldero propio con niveles 1, 2 y 3. Estos calderos se registran mediante el sistema de contenido de fluidos de NeoForge y conservan el fluido dentro del caldero en lugar de reemplazarlo por un bloque de fluido del mundo.

Los modelos de los calderos usan la geometría de caldero de Minecraft para representar correctamente la superficie del fluido en cada nivel. Cada resina utiliza su textura de ámbar correspondiente y la leche utiliza una textura propia.

Los recursos visuales principales son:

- `assets/skybonsai/blockstates/`
- `assets/skybonsai/models/block/`
- `assets/skybonsai/textures/block/cauldron_bottom.png`
- `assets/skybonsai/textures/block/cauldron_inner.png`
- `assets/skybonsai/textures/block/cauldron_side.png`
- `assets/skybonsai/textures/block/cauldron_top.png`
- `assets/skybonsai/textures/block/milk_still.png`
- `assets/skybonsai/textures/block/<tipo>_amber.png`

La textura base del recipiente procede de los recursos de referencia del proyecto.

## Crecimiento acelerado al agacharse

Al empezar a agacharse, el mod busca macetas cercanas en un área aproximada de 9 × 5 × 9 bloques.

- Cada maceta compatible recibe un impulso de 20 ticks.
- Se generan partículas de aldeano feliz cuando una maceta recibe el impulso.
- Las macetas maduras o sin retoño no se aceleran.
- También existe compatibilidad reflectiva con las macetas del mod Bonsai Trees cuando está instalado.

## Compatibilidad con Jade

Jade es una dependencia opcional. No se incluye dentro del JAR ni es necesario para iniciar el mod.

Cuando Jade está instalado y se mira una maceta, el tooltip puede mostrar:

- El retoño almacenado.
- El sustrato almacenado.
- El tiempo aproximado restante para crecer.
- El retoño como icono de la maceta.

## API para otros mods

Sky Bonsai ofrece una API pública para que otros mods registren árboles de recursos sin duplicar el sistema de retoños.

La clase principal es:

```java
com.skybonsai.api.OreSaplingCompat
```

Permite vincular retoños, registrar identificadores de minerales, asociar ingredientes, definir colores y drops, crear retoños y consultar o eliminar definiciones registradas.

## Configuración de recetas

El archivo de configuración se genera como:

```text
config/skybonsai-recipes.toml
```

Opciones disponibles:

- `enable_vanilla_saplings`: activa o desactiva las recetas de retoños normales.
- `enable_ore_saplings`: activa o desactiva las recetas de retoños creados directamente con menas.
- `enable_acorn_processing`: activa o desactiva las recetas de horno y ahumador de bellotas.
- `enable_tree_processing`: activa o desactiva las recetas de ámbar y procesamiento de árboles.
- `disabled_recipes`: lista de IDs concretos que deben desactivarse.

Ejemplo:

```toml
disabled_recipes = ["skybonsai:iron_sapling", "skybonsai:gold_amber"]
```

## Estructura principal del proyecto

```text
skybonsai/
├── build.gradle
├── gradle.properties
├── settings.gradle
├── pack.mcmeta
├── META-INF/
│   └── neoforge.mods.toml
├── src/main/java/com/skybonsai/
│   ├── SkyBonsai.java
│   ├── ModBlocks.java
│   ├── ModItems.java
│   ├── api/
│   ├── block/
│   ├── client/
│   ├── compat/
│   ├── config/
│   ├── fluid/
│   ├── ore/
│   ├── registry/
│   ├── tree/
│   └── twerk/
├── assets/skybonsai/
│   ├── blockstates/
│   ├── items/
│   ├── lang/
│   ├── models/
│   └── textures/
└── data/
    ├── minecraft/
    │   └──tags/
    │       ├── block/
    │       │   └──mineable/
    │       └── items/
    ├── neoforge/
    │   └──data_maps
    │       ├── block/
    │       │   └──mineable/
    │       └── items/
    └── skybonsai/
        ├── loot_table/
        │   └── blocks/
        ├── recipe/
        └── tags/
            ├── fluid/
            └── item/
```

## Paquetes principales

- `api`: API pública para integraciones de minerales y retoños.
- `block`: bloques, entidades de bloque y lógica de las macetas.
- `client`: renderizado de macetas y registro de modelos y fluidos.
- `compat`: integraciones opcionales con Jade y Bonsai Trees.
- `config`: configuración común y filtrado de recetas.
- `fluid`: fluidos propios, calderos y sus interacciones.
- `ore`: bloques de retoños de mena y datos de sus definiciones.
- `registry`: registros de bloques, objetos, entidades, fluidos y pestañas creativas.
- `tree`: catálogo central de tipos de árboles, objetos, nombres y colores.
- `twerk`: aceleración del crecimiento al agacharse.

## Compilación

Desde la carpeta `skybonsai`, ejecutar:

```text
gradle build --no-daemon
```

La compilación produce el JAR del mod dentro de `build/libs/`.

## Estado actual

La versión `1.2.7` incluye la base de árboles bonsái, recetas, API de compatibilidad, integración opcional con Jade, fluidos de leche y resina, creación de resina mediante calderos personalizados y texturas de caldero para cada fluido.
