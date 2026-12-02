## Contrato de la API

**API utilizada:** [Star Wars API (SWAPI)](https://swapi.dev/)

### 1. Campos utilizados del recurso `people`

Los siguientes campos se utilizan para construir los modelos de dominio de Holocrón:

| Campo JSON | Tipo en JSON | Campo en el modelo de dominio | Tipo Kotlin |
|---|---|---|---|
| `name` | String | `nombre` | String |
| `height` | String | `alturaCm` | Int? |
| `mass` | String | `masaKg` | Double? |
| `birth_year` | String | `anioNacimiento` | String |
| `gender` | String | `genero` | String |
| `homeworld` | String (URL) | `planetaNatal` | String |
| `films` | Array de String (URL) | `peliculas` | List<String> |
| `url` | String (URL) | `id` | Int |

El campo `url` no proporciona un identificador independiente. El Mapper extrae el número de la URL mediante `idDesdeUrl()`.

Los campos `height` y `mass` llegan como cadenas de texto y requieren conversión. Para la masa se utiliza `aDoubleONull()`, que elimina las comas y convierte los valores no numéricos, como `"unknown"`, en `null`. La altura se convierte mediante `toIntOrNull()`.

### 2. Paginación

Al consultar `people/?page=9`, la API devuelve:

- `next`: `null`.
- `previous`: `https://swapi.dev/api/people/?page=8`.

Esto indica que la página 9 es la última página disponible. En Holocrón, el campo `next` permite determinar si existen más resultados. El Mapper establece `hayMas = next != null`, por lo que el botón «Cargar más» deja de mostrarse cuando no hay otra página.

### 3. Identificadores y recursos inexistentes

La consulta `people/1/` devuelve el personaje Luke Skywalker con respuesta HTTP `200 OK`.

Al consultar `people/17/`, la API devuelve:

`{"detail":"Not found."}`

El código HTTP debe documentarse como `404 Not Found`, una vez confirmado en la evidencia de la respuesta.

Esto demuestra que no se debe asumir que todos los identificadores numéricos corresponden a un personaje disponible. La aplicación debe gestionar los recursos inexistentes sin provocar un cierre inesperado.

### 4. Orden de las películas

Al consultar `films/`, la API entrega las películas en el siguiente orden de episodios:

`4, 5, 6, 1, 2, 3`.

Holocrón las muestra ordenadas por episodio:

`1, 2, 3, 4, 5, 6`.

Este ordenamiento se realiza en el Repository antes de entregar los datos a la interfaz.