# API de compatibilidad de Sky Bonsai

La API publica permite que otro mod registre una mena sin crear un sapling, bloque o receta propios.

## Dependencia

Usa Sky Bonsai como `compileOnly` y comprueba que el mod este cargado antes de llamar a la API.

```gradle
dependencies {
    compileOnly files("libs/skybonsai-1.0.5.jar")
}
```

## Registro sencillo

```java
import com.skybonsai.api.OreSaplingCompat;
import com.skybonsai.api.OreSaplingRegistration;
import net.minecraft.resources.Identifier;

OreSaplingRegistration result = OreSaplingCompat.register(
        Identifier.fromNamespaceAndPath("examplemod", "tin_ore"),
        ExampleItems.TIN_ORE,
        ExampleItems.RAW_TIN,
        ExampleItems.TIN_INGOT,
        0xA8BCC6
);
```

El registro devuelve `accepted() == false` si el ID esta repetido o alguna referencia es nula. No se debe lanzar la excepcion durante el arranque del mod.

## Drops personalizados

```java
OreSaplingRegistration result = OreSaplingCompat.register(
        Identifier.fromNamespaceAndPath("examplemod", "ruby_ore"),
        ExampleBlocks.RUBY_ORE,
        0xD43B5A,
        (sapling, random) -> List.of(
                new ItemStack(ExampleItems.RAW_RUBY),
                new ItemStack(ExampleItems.RUBY)
        )
);
```

El proveedor recibe el sapling con sus datos y un `RandomSource`. Si devuelve `null` o falla, la API devuelve una lista vacia para evitar que una compatibilidad defectuosa cierre el juego.

## Crear el sapling

Sky Bonsai enlaza internamente su item generico mediante `bindSaplingItem`. Un mod de compatibilidad puede pedir el resultado asi:

```java
Optional<ItemStack> sapling = OreSaplingCompat.createSapling(new ItemStack(ExampleItems.TIN_ORE));
```

El `ItemStack` resultante contiene:

- `ore_id`: ID del item de mena registrado.
- `color`: color RGB usado por la representacion del sapling.

## Consultar drops

```java
List<ItemStack> drops = OreSaplingCompat.createDrops(saplingStack, random);
```

Una referencia nula, un ID invalido, una mena no registrada o un proveedor que falle producen un resultado vacio y no interrumpen el juego.

## API publica

- `OreSaplingCompat.register(...)`
- `OreSaplingCompat.unregister(...)`
- `OreSaplingCompat.find(...)`
- `OreSaplingCompat.createSapling(...)`
- `OreSaplingCompat.createDrops(...)`
- `OreSaplingCompat.getColor(...)`
- `OreSaplingDefinition`
- `OreSaplingDrops`
- `OreSaplingRegistration`
