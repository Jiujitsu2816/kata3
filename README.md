# Kata 3 – Consumo de un servicio web y serialización JSON

**Rama final evaluable:** `master`

## Objetivo

Consumir un servicio web con `java.net.http.HttpClient`, convertir la respuesta JSON en objetos
Java con Gson, filtrar las tareas completadas y guardar con Gson un resumen en un fichero JSON UTF-8.

Servicio usado: `https://jsonplaceholder.typicode.com/todos` (lista pública de tareas de ejemplo).

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | **25 o superior** (`maven.compiler.release` = 25) |
| Maven | 3.9 o superior (o el Maven integrado de IntelliJ) |
| Gson | 2.11.0 (la descarga Maven) |
| JUnit | 5.11.4 (solo para los tests) |

## Compilar y ejecutar

```bash
mvn compile exec:java
```

Argumentos opcionales, en este orden: URL, fichero de salida y tiempo de espera en segundos.

```bash
mvn compile exec:java -Dexec.args="https://jsonplaceholder.typicode.com/todos output/completed_todos.json 5"
```

En PowerShell, el parámetro va entero entre comillas: `"-Dexec.args=…"`.

Valores por defecto: la URL de jsonplaceholder, `output/completed_todos.json` y 5 segundos.

## Ejemplo de entrada y resultado

Respuesta del servicio (recortada):

```json
[{"id":1,"userId":1,"title":"The Island","completed":true},
 {"id":2,"userId":1,"title":"Nope","completed":false}]
```

Fichero generado:

```json
{
  "titles": [
    "The Island"
  ],
  "total": 1
}
```

## Estructura y clases principales

```text
src/main/java/software/ulpgc/kata3/
├── Main.java                         Lee la configuración y conecta cliente → filtro → escritor
├── client/TodoClient.java            Único componente que usa HttpClient: GET, timeout, estado, Gson
├── client/exceptions/                ServiceException y sus subclases:
│     HttpStatusException             el servidor respondió con un estado distinto de 2xx
│     ServiceUnavailableException     no se pudo conectar o se agotó el tiempo
│     InvalidResponseException        el cuerpo no es el JSON esperado
├── model/Todo.java                   Campos que se leen del servicio (id, userId, title, completed)
├── model/CompletedSummary.java       Campos de salida (titles, total)
├── transform/CompletedFilter.java    Transformación pura: tareas → resumen (no sabe de HTTP ni ficheros)
└── output/JsonSummaryWriter.java     Serializa el resumen con Gson en UTF-8

src/test/java/software/ulpgc/kata3/
├── client/TodoClientTest.java        Cliente contra un servidor HTTP local
└── transform/CompletedFilterTest.java
```

## Errores controlados

El estado HTTP se comprueba **antes** de deserializar. Cada tipo de error tiene su mensaje y su código de salida:

| Caso | Mensaje | Código de salida |
|---|---|---|
| Estado HTTP distinto de 2xx | `[ERROR HTTP] El servicio respondió con HTTP 404 en …` | 1 |
| Conexión rechazada | `[ERROR DE CONEXIÓN/TIMEOUT] No se pudo conectar con …` | 2 |
| Tiempo agotado | `[ERROR DE CONEXIÓN/TIMEOUT] Tiempo de espera agotado (2 s) en …` | 2 |
| JSON inválido | `[JSON INVÁLIDO] La respuesta no es un JSON válido: …` | 3 |
| No se puede escribir el fichero | `[ERROR AL ESCRIBIR] No se pudo guardar …` | 4 |
| Segundos no numéricos | `[ARGUMENTOS] Uso: [url] [fichero de salida] [segundos]. …` | 5 |

## Verificación

- `CompletedFilterTest`: con la entrada de ejemplo produce `{"titles":["The Island"],"total":1}`;
  con una lista vacía, `{"titles":[],"total":0}`.
- `TodoClientTest`: levanta un servidor HTTP local (`com.sun.net.httpserver.HttpServer`) que devuelve
  200, 500, un JSON roto y una respuesta lenta, y comprueba cada excepción. También comprueba que
  `userId` se lee bien y que un puerto cerrado da `ServiceUnavailableException`.

Salida de `mvn test`:

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.kata3.client.TodoClientTest
[INFO] Tests run: 2, Failures: 0, Errors: 0, Skipped: 0 -- in software.ulpgc.kata3.transform.CompletedFilterTest
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Ejecución real:

```text
Recibidas 200 tareas, 90 completadas. Resultado en ...\kata3\output\completed_todos.json
```

Error controlado (argumentos `https://jsonplaceholder.typicode.com/noexiste x.json 5`):

```text
[ERROR HTTP] El servicio respondió con HTTP 404 en https://jsonplaceholder.typicode.com/noexiste
Process finished with exit code 1
```

## Repeticiones

| Repetición | Rama / etiqueta | Variación |
|---|---|---|
| 1 | `first`, etiqueta `rep1` | Versión por capas con errores controlados (integrada en `master`) |
| 2 | etiqueta `rep2` (antiguo `master`) | Una sola clase contra dummyjson, sin control de errores |
| 3 | `try3`, etiqueta `rep3` | Repetición de la 2 con la misma estructura |
| 4 | `rep4` | Cuarto argumento opcional `userId` para filtrar las tareas de un usuario |

## Vídeo

[Vídeo explicativo](PON_AQUI_EL_ENLACE) (máximo 7 minutos)

## Uso de IA

Usé Claude para revisar la kata frente a la rúbrica. Me señaló que `master` tenía la versión de una
sola clase, el error de `userid`/`userId`, las erratas en los nombres, el charset implícito y las
dependencias de JUnit mal puestas en el `pom.xml`, y me propuso los tests con un servidor HTTP local.
Revisé cada cambio, lo apliqué yo en IntelliJ y lo comprobé con `mvn test` y ejecutando el programa.