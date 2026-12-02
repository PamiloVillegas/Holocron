# Investigación dirigida — Holocrón Galáctico

## Tema 1 — Arquitectura recomendada por Google

Google recomienda organizar una aplicación, como mínimo, en dos capas:
- **Capa de UI:** presenta la información al usuario y recibe sus interacciones. En Holocrón está compuesta por las pantallas desarrolladas con Jetpack Compose y los ViewModels, que administran el estado de cada pantalla.
- **Capa de datos:** obtiene, transforma y proporciona los datos de la aplicación. En Holocrón incluye `StarWarsRepository`, `StarWarsApiService`, los DTO, los Mapper y `RetrofitClient`.

Existe también una **capa de dominio**, opcional, que permite organizar reglas de negocio complejas o reutilizables. Holocrón no implementa una capa independiente de este tipo.
La fuente única de verdad, significa que cada dato tiene un único responsable de modificarlo. Esto evita que diferentes componentes mantengan versiones contradictorias de la misma información. En el estado de las pantallas de Holocrón, ese responsable es el ViewModel correspondiente.

**Clases de Holocrón:**

CAPA DE UI
├── HomeScreen
├── PersonajesScreen
├── DetalleScreen
├── PeliculasScreen
├── PersonajesViewModel
├── DetalleViewModel
├── PeliculasViewModel
└── Estados comunes y UiState

          │
          ▼

CAPA DE DATOS
├── StarWarsRepository
├── StarWarsApiService
├── RetrofitClient
├── DTO
├── Mappers
└── Modelos de dominio

          │
          ▼

       SWAPI

Esta separación permite modificar la forma de obtener los datos sin tener que cambiar directamente las pantallas.

### Fuentes
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer



## Tema 2 — MVVM y Flujo de Datos Unidireccional

En Jetpack Compose, MVVM organiza la interfaz en tres componentes. El **Model** representa los datos y la lógica para obtenerlos; en Holocrón está relacionado con los modelos y `StarWarsRepository`. La **View** corresponde a los Composables, como `PersonajesScreen`, que muestran la información y comunican las acciones del usuario. El **ViewModel** administra el estado de la pantalla y ejecuta las operaciones necesarias a través del Repository.
Los ViewModels exponen `StateFlow` porque permite observar el estado sin modificarlo directamente. La modificación queda controlada mediante un `MutableStateFlow` privado. Si la pantalla pudiera escribir el estado, podría alterar información sin pasar por las validaciones del ViewModel y provocar inconsistencias.
El estado sobrevive a una rotación porque Android conserva la instancia del ViewModel durante los cambios de configuración. Así, al reconstruirse el Composable, puede observar nuevamente el estado existente sin tener que iniciar necesariamente otra petición.
Este flujo es unidireccional: el estado baja del ViewModel hacia la pantalla y los eventos del usuario suben desde la pantalla hacia el ViewModel.

### Fuentes
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture


## Tema 3 — Patrón Repository, DTO y Mapper

El patrón Repository centraliza el acceso a los datos y evita que los ViewModels dependan directamente de la API. En Holocrón, `StarWarsRepository` consulta SWAPI, coordina las respuestas, aplica las conversiones y entrega resultados a los ViewModels. Si se cambia SWAPI por otra API con diferente estructura JSON, se deberán adaptar principalmente los DTO, el servicio y los Mapper, procurando conservar los modelos de dominio para no modificar innecesariamente los ViewModels y las pantallas.
Un DTO representa los datos tal como llegan del servidor, mientras que un modelo de dominio contiene información preparada para utilizarse en la aplicación. Por ejemplo, el campo `mass` llega como texto: `"77"`, `"unknown"` o `"1,358"`. El Mapper convierte `"77"` en `77.0`, transforma `"unknown"` en `null` y elimina la coma de `"1,358"` antes de convertirlo en `1358.0`. En Holocrón, la masa del modelo `DetallePersonaje` es de tipo `Double?`.
La limpieza debe realizarse en la capa de datos, específicamente en los Mapper. No corresponde al Composable porque su responsabilidad es presentar la información, no interpretar el formato de la API. Así se evita duplicar conversiones y se mantiene la interfaz independiente del servicio externo.

### Fuentes
- https://developer.android.com/topic/architecture/data-layer
- https://developer.android.com/topic/architecture


### Tema 4 — Modelado de estados de UI

1. Utilizar una `sealed interface` permite definir un conjunto limitado de estados posibles y diferenciarlos claramente. Si utilizáramos varios booleanos, podrían aparecer combinaciones contradictorias, como indicar simultáneamente que la pantalla está cargando, tiene un error y está vacía. Con `sealed interface`, cada estado principal tiene una representación concreta y se puede manejar mediante `when`.
2. En la pantalla de personajes existen cuatro estados principales: `Loading`, cuando se carga información; `Success`, cuando se obtienen personajes; `Empty`, cuando una búsqueda no encuentra resultados; y `Error`, cuando falla la carga inicial o la búsqueda. Dentro de `Success` también se contemplan la carga de otra página (`cargandoMas`), un error de paginación (`errorPaginacion`) y la disponibilidad de más resultados (`hayMas`).
3. Un estado imposible es una combinación de condiciones que no debería ocurrir, por ejemplo, mostrar simultáneamente una carga inicial y un error de pantalla completa. La `sealed interface` evita que se representen simultáneamente varios estados principales incompatibles. Sin embargo, las propiedades internas de `Success` también deben controlarse correctamente desde el ViewModel.

### Fuentes
- https://developer.android.com/topic/architecture/ui-layer
- https://kotlinlang.org/docs/sealed-classes.html


### Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

1. La concurrencia estructurada organiza las tareas asíncronas dentro de alcances definidos. En Holocrón, `viewModelScope` vincula las operaciones al ciclo de vida del ViewModel y cancela sus coroutines cuando este se destruye. `coroutineScope { }` agrupa tareas relacionadas, espera a que terminen y propaga la cancelación si una falla.
2. `launch` inicia una coroutine que no necesita devolver un resultado y retorna un `Job`. `async` inicia una tarea cuyo resultado se obtiene posteriormente mediante `await()`. En el proyecto, el ViewModel utiliza `launch` para consultar el Repository y actualizar el estado. El Repository utiliza `async` para consultar simultáneamente el planeta y las películas de un personaje.
3. El detalle de Luke requiere primero una petición para obtener el personaje (300 ms). Después se consulta su planeta y sus cuatro películas. En secuencia, las seis peticiones tardarían aproximadamente 1.800 ms. En paralelo, las cinco consultas dependientes tardarían aproximadamente 300 ms adicionales, para un total estimado de 600 ms. Son tiempos teóricos.
4. `CancellationException` debe relanzarse porque representa una cancelación, no un error normal. Capturarla como un fallo podría impedir la propagación correcta de la cancelación hacia las tareas relacionadas.

### Fuentes
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

### Tema 6 — Manejo de errores en red

1. `IOException` representa problemas de comunicación, como la falta de conexión o el agotamiento del tiempo de espera. `HttpException` representa una respuesta HTTP de error enviada por el servidor. En Holocrón, consultar `people/17/` produce un HTTP 404 porque el recurso no existe, mientras que una consulta sin internet puede producir un `IOException`.
2. El Repository devuelve `Result<T>` para centralizar la captura de excepciones y entregar un resultado controlado: `success` cuando la operación funciona o `failure` cuando ocurre un error. Así, el ViewModel puede gestionar ambos casos sin capturar directamente las excepciones de red. Posteriormente, los errores se convierten en mensajes comprensibles para el usuario.
3. Los mensajes propuestos son:
    - Sin internet: «No hay conexión a internet. Comprueba tu conexión e inténtalo de nuevo».
    - Recurso no encontrado: «El recurso solicitado no existe o no está disponible».
    - Error del servidor (5xx): «Estamos experimentando un problema temporal. Inténtalo de nuevo más tarde».

### Fuentes
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/
