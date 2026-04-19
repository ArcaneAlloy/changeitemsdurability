# Change Items Durability — NeoForge 1.21.1 Port

Port del mod original de Forge 1.19.2 a NeoForge 1.21.1.

## Requisitos
- NeoForge para Minecraft 1.21.1
- Java 21

## Instalación
Copia el `.jar` compilado a la carpeta `mods/`.

## Configuración
El mod lee el archivo `config/changeitemsdurability.conf` al cargar el juego.
El formato es **idéntico** al mod original:

```
items {
    "modid:nombre_item"=DURABILIDAD
    "minecraft:diamond_sword"=750
    "minecraft:netherite_sword"=1250
}
```

Si el archivo no existe, se crea uno vacío automáticamente con un ejemplo comentado.

## Compilar desde código fuente

### Requisitos previos
- JDK 21
- Conexión a internet (para descargar NeoForge y dependencias)

### Pasos

```bash
# Clonar/copiar el proyecto
cd changeitemsdurability

# En Linux/Mac:
./gradlew build

# En Windows:
gradlew.bat build
```

El `.jar` resultante estará en `build/libs/changeitemsdurability-1.0.0.jar`.

### Descargar Gradle Wrapper (necesario antes del primer build)

```bash
gradle wrapper --gradle-version 8.8
```

O descarga el wrapper manualmente desde https://gradle.org/releases/

## Diferencias respecto al original
- Actualizado a **NeoForge** (en lugar de Forge)
- Usa **Java 21** y la API moderna de NeoForge
- El archivo de configuración `.conf` mantiene el **mismo formato** que el original
- El registro de items se parchea en `FMLLoadCompleteEvent` para garantizar que todos los mods hayan registrado sus items

## Notas técnicas
La durabilidad (`maxDamage`) se modifica via **reflection** sobre el campo privado de `Item`,
igual que hacía el mod original internamente. Esto es compatible con todos los items de cualquier mod,
siempre que estén registrados en el registro de Minecraft.

## Licencia
MIT
