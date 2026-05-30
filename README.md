# ESPE-Plus - Inventario de Hardware

Este proyecto implementa un modulo de inventario tecnologico para el ecosistema ESPE-Tech, tomando como referencia la estructura base de ESPE-Plus. El objetivo principal es procesar un conjunto grande de equipos de laboratorio y generar un reporte comparativo usando dos formas de resolver el mismo problema: programacion imperativa y programacion funcional/declarativa.

## Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- PostgreSQL con Docker Compose
- Gradle
- LangChain4j con `@AiService`

PostgreSQL se expone en el puerto `55433` para evitar conflictos con instalaciones locales que normalmente usan `5432`.

## Arquitectura del modulo

La solucion mantiene una separacion por capas:

- `persistence`: contiene la entidad `HardwareEntity`, los enums `HardwareCategoria` y `HardwareEstado`, y el repositorio `HardwareRepository`.
- `domain.service`: contiene la logica del caso de uso en `HardwareInventoryService`.
- `domain.dto`: define las respuestas que se envian al cliente.
- `web.controller`: expone el endpoint REST mediante `HardwareInventoryController`.
- `config`: carga 10,000 registros iniciales de hardware cuando la tabla esta vacia.

Esta division permite que el controlador no tenga logica de negocio, que el servicio concentre el procesamiento y que la persistencia quede aislada mediante el repositorio.

## Entidad principal

La entidad `HardwareEntity` representa los equipos tecnologicos almacenados en la base de datos. Sus campos principales son:

- `id`
- `modelo`
- `categoria`: `LAPTOP`, `PC`, `SERVIDOR`
- `precio`
- `fechaCompra`
- `estado`: `ACTIVO`, `DEBAJA`

## Endpoint REST

```http
GET /espe-plus/api/hardware/inventario/comparativa
```

El endpoint retorna dos reportes generados desde el mismo conjunto de datos:

- `imperativo`
- `funcional`

Cada reporte contiene la categoria, cantidad de equipos, valor total, precio promedio y equipo mas caro.

## Criterios del procesamiento

El sistema procesa 10,000 registros de hardware y aplica las siguientes reglas:

1. Considera solo equipos con estado `ACTIVO`.
2. Considera solo equipos comprados en los ultimos 5 anios.
3. Agrupa los equipos por categoria.
4. Calcula el valor total por categoria.
5. Calcula el precio promedio por categoria.
6. Obtiene el equipo mas caro de cada categoria.

## Implementacion imperativa

El metodo `generarReporteImperativo` resuelve el problema usando estructuras tradicionales de control:

- `for`
- `if`
- `EnumMap`
- acumuladores manuales

En este enfoque, el algoritmo se escribe paso a paso. Se recorre la lista completa, se valida cada equipo y se actualizan manualmente los mapas de totales, cantidades y equipos mas caros.

Este estilo permite ver con claridad como se modifica el estado interno del algoritmo. Es util cuando se quiere seguir la ejecucion linea por linea, aunque requiere mas cuidado porque cada acumulador debe actualizarse correctamente.

Lineas aproximadas del metodo: 45 lineas no vacias.

## Implementacion funcional/declarativa

El metodo `generarReporteFuncional` resuelve el mismo problema usando Java Streams:

- `filter`
- `collect`
- `Collectors.groupingBy`
- `Collectors.summarizingDouble`
- `reduce`
- `Optional`

En este enfoque, la solucion se expresa como una secuencia de transformaciones sobre los datos. Primero se filtran los equipos activos y recientes, luego se agrupan por categoria y finalmente se calcula el resumen de cada grupo.

Este estilo reduce parte del codigo manual y hace que la intencion del procesamiento sea mas directa. Su desventaja principal es que requiere conocer bien la API de Streams para leerlo con facilidad.

Lineas aproximadas del metodo y auxiliar funcional: 41 lineas no vacias.

## Comparacion tecnica

Los dos enfoques recorren el conjunto de datos y agrupan por categoria, por lo que su complejidad general es similar para este caso. La diferencia principal esta en la forma de expresar el algoritmo.

El enfoque imperativo da mas control directo sobre cada paso. Es mas explicito, pero tambien mas propenso a errores si se olvida actualizar una cantidad, un total o el equipo mas caro.

El enfoque funcional es mas compacto y separa mejor las operaciones de filtrado, agrupacion y resumen. Para mantenimiento resulta mas comodo cuando el equipo de desarrollo domina Streams, porque el codigo se enfoca mas en que se quiere obtener y menos en como actualizar cada variable.

En este proyecto, el enfoque imperativo ayuda a entender la mecanica interna del algoritmo, mientras que el enfoque funcional ofrece una version mas declarativa y mantenible del mismo procesamiento.

## Servicio de resumen

Se extendio `ESPEPlusAIService` con un metodo para generar un resumen dinamico del inventario. Si el servicio externo no responde, el sistema devuelve un resumen local para que el endpoint siga funcionando.

## Ejecucion local

Levantar la base de datos:

```bash
docker compose up -d
```

Ejecutar la aplicacion desde IntelliJ IDEA usando la clase:

```text
EspePlusApplication
```

Probar el endpoint:

```text
http://localhost:8090/espe-plus/api/hardware/inventario/comparativa
```

## Pruebas

Se agrego una prueba unitaria para verificar que la implementacion imperativa y la funcional entreguen el mismo resultado con datos controlados.

Comando:

```bash
./gradlew test
```

Resultado esperado:

```text
BUILD SUCCESSFUL
```
