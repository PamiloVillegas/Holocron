# Análisis de pruebas de robustez – Holocrón Galáctico

## Parte 6 – Experimentos y pruebas de robustez ##

### E1. Sin conexión a internet desde el inicio ###
- **Qué esperaba:** Que la aplicación detectara la ausencia de conexión y mostrara un mensaje de error, sin cerrarse. Al recuperar internet y pulsar Reintentar, esperaba que cargara la lista de personajes.
- **Qué ocurrió realmente:** Al abrir la sección Personajes sin conexión, apareció el mensaje: "Sin conexión. Revisa tu internet o inténtalo de nuevo". Después de restablecer la conexión y pulsar Reintentar, la lista de personajes se cargó correctamente.
- **¿Se presentó algún error?** ¿Cómo se corrigió?: No se presentó ningún error de funcionamiento. La aplicación respondió correctamente a la pérdida y recuperación de conexión.
- **Evidencia:** Captura de pantalla del mensaje sin conexión y captura de la lista de personajes recuperada.

### E2. Pérdida de conexión durante la paginación
- **Qué esperaba:** Que al perder la conexión durante la paginación, la aplicación conservara los personajes cargados y mostrara un mensaje de error. Al recuperar internet y pulsar Reintentar, esperaba que se cargara la siguiente página.
- **Qué ocurrió realmente:** Al desactivar internet y pulsar Cargar más, apareció el mensaje "Sin conexión. Revisa tu internet e inténtalo de nuevo". La lista inicial se mantuvo. Al pulsar Reintentar sin conexión, el mensaje permaneció. Después de recuperar internet y pulsar nuevamente Reintentar, se cargó la siguiente página de personajes.
- **¿Se presentó algún error? ¿Cómo se corrigió?:** No se presentó ningún error de funcionamiento. La aplicación conservó los datos existentes y permitió continuar la paginación después de recuperar la conexión.
- **Evidencia:** Capturas de la lista conservada con el mensaje de error y de la siguiente página cargada después de recuperar internet.

### E3. Búsqueda sin resultados
- **Qué esperaba:** Que al buscar un término sin coincidencias, la aplicación mostrara un estado vacío informativo, sin cerrarse ni presentar una pantalla en blanco.
- **Qué ocurrió realmente:** Al buscar el término "xyz", la aplicación mostró correctamente el estado vacío indicando que no se encontraron personajes.
- **¿Se presentó algún error? ¿Cómo se corrigió?:** No se presentó ningún error de funcionamiento. El comportamiento fue el esperado.
- **Evidencia:** Captura de pantalla del estado vacío después de realizar la búsqueda "xyz".

### E4. Consulta de un recurso inexistente
- **Qué esperaba:** Que al consultar un personaje con ID 17, inexistente en la API, la aplicación recibiera el error 404 y mostrara un mensaje informativo, sin cerrarse.
- **Qué ocurrió realmente:** Al pulsar el botón temporal "Probar recurso inexistente", la aplicación mostró el mensaje "No se encuentra ese personaje en Holocrón".
- **¿Se presentó algún error? ¿Cómo se corrigió?:** No se presentó ningún error de funcionamiento. La aplicación manejó correctamente la respuesta de recurso inexistente.
- **Evidencia:** Captura de pantalla del mensaje mostrado al consultar el personaje con ID 17.

### E5. Rotación durante la carga
- **Qué esperaba:** Que al rotar el dispositivo durante la carga del detalle, la información se conservara y no se ejecutara una petición duplicada.
- **Qué ocurrió realmente:** Después de abrir el detalle de Luke Skywalker y rotar el Motorola G34, la pantalla conservó su información. En Logcat se registró "Detalle 1 en 247 ms". Después de la rotación no apareció una segunda medición de carga del mismo detalle.
- **¿Se presentó algún error? ¿Cómo se corrigió?:** No se presentó ningún error de funcionamiento ni se detectó una carga duplicada.
- **Evidencia:** Captura de Logcat donde se observa la medición "Detalle 1 en 247 ms" y los registros posteriores a la rotación.

### E6. Comparación de ejecución secuencial y paralela

- **Método de medición:** Se realizaron tres ejecuciones del detalle de Luke Skywalker (ID 1) con cada estrategia. Se registró en Logcat el tiempo transcurrido desde la consulta del personaje hasta la construcción del detalle.

- **Resultados secuenciales:**

| Intento | Tiempo |
|---|---:|
| 1 | 405 ms |
| 2 | 504 ms |
| 3 | 554 ms |
| **Promedio** | **487,67 ms** |

- **Resultados paralelos:**

| Intento | Tiempo |
|---|---:|
| 1 | 401 ms |
| 2 | 366 ms |
| 3 | 427 ms |
| **Promedio** | **398 ms** |

- **Promedios:** La ejecución secuencial tardó 487,67 ms en promedio y la paralela 398 ms. La estrategia paralela redujo el tiempo promedio en 89,67 ms, aproximadamente un 18,4 %.

- **Comparación y análisis:** La ejecución paralela fue más rápida en promedio. Esto se debe a que las solicitudes del planeta y las películas se realizan concurrentemente mediante async y awaitAll, mientras que la versión secuencial espera a que termine cada solicitud antes de iniciar la siguiente. Los resultados pueden variar por las condiciones de red y ejecución.

- **Evidencia:** Capturas de Logcat con las mediciones de ambas estrategias.