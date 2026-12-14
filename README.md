[README.md](https://github.com/user-attachments/files/36345842/README.md)
# Kata 3 – Consumo de un servicio web y serialización JSON

<!-- Antes de subir este README: sustituye todo lo marcado con TODO y borra estos comentarios.
     Este README describe la versión de la rama `first`, que debe integrarse en `master`. -->

**Rama final evaluable:** `master`

## Objetivo

Consumir un servicio web con `java.net.http.HttpClient`, convertir la respuesta JSON en objetos
Java con Gson, filtrar las tareas completadas y guardar con Gson un resumen en un fichero JSON UTF-8.

Servicio usado: `https://jsonplaceholder.typicode.com/todos` (lista pública de tareas de ejemplo).

## Requisitos

| Herramienta | Versión |
|---|---|
| JDK | **25 o superior** |
| Maven | 3.9 o superior |
| Gson | 2.11.0 (la descarga Maven) |

## Compilar y ejecutar

```bash
mvn compile exec:java
```

Argumentos opcionales, en este orden: URL, fichero de salida y tiempo de espera en segundos.

```bash
mvn compile exec:java -Dexec.args="https://jsonplaceholder.typicode.com/todos output/completed_todos.json 5"
```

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
```

<!-- TODO: ajusta los nombres si no aplicas los renombrados propuestos (All → Todo, etc.). -->

## Errores controlados

El estado HTTP se comprueba **antes** de deserializar. Cada tipo de error tiene su mensaje y su código de salida:

| Caso | Mensaje | Código de salida |
|---|---|---|
| Estado HTTP distinto de 2xx | `[ERROR HTTP] El servicio respondio con HTTP 500 en …` | 1 |
| Conexión rechazada | `[ERROR DE CONEXIÓN/TIMEOUT] No se pudo conectar con …` | 2 |
| Tiempo agotado | `[ERROR DE CONEXIÓN/TIMEOUT] Tiempo de espera agotado (2 s) en …` | 2 |
| JSON inválido | `[JSON INVÁLIDO] La respuesta no es un JSON válido: …` | 3 |
| No se puede escribir el fichero | `[ERROR AL ESCRIBIR] …` | 4 |

## Verificación

- `CompletedFilterTest`: con la entrada de ejemplo produce `{"titles":["The Island"],"total":1}`.
- `TodoClientTest`: levanta un servidor HTTP local (`com.sun.net.httpserver.HttpServer`) que devuelve
  200, 500, un JSON roto y una respuesta lenta, y comprueba cada excepción.
- Prueba de conexión rechazada con un puerto cerrado.

<!-- TODO: pega la salida de mvn test y de una ejecución real. -->

## Repeticiones

| Repetición | Rama / etiqueta | Variación |
|---|---|---|
| 1 | `first` | Versión completa con capas y errores |
| 2 | `try 2` / `final` (master antiguo) | <!-- TODO: versión en una sola clase con dummyjson --> |
| 3 | `try3` | <!-- TODO --> |
| 4 | <!-- TODO --> | <!-- TODO --> |

## Vídeo

[Vídeo explicativo](TODO) <!-- máximo 7 minutos -->

## Uso de IA

<!-- TODO: describe con honestidad cómo usaste la IA. -->
