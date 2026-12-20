# Carpeta Controller

- Clases encargadas de recibir las peticiones del usuario y asegurar el manejo adecuada de las mismas

## HomeController
-Gestiona las rutas que aparecen desde el main siendo:

 | Método | Ruta | Vista |
 |---|---|---|
 | GET | `/` | `home` |
 | GET | `/login` | `login` |
 | GET | `/Register` | `Register` |
 | POST | `/Register` | Procesa el registro y muestra `Register` si ocurre un error |
 | GET | `/Formulary` | `Formulary` |

En el registro, el formulario envía el nombre de usuario, el email y la contraseña. También puede incluir `next` y `favoritePropertyId` cuando el usuario llega desde la lista de deseos.

## Flujo de registro

1. El usuario envía el formulario a `POST /Register`.
2. `HomeController` llama a `UserService` para crear la cuenta. Si se recibió un `favoritePropertyId`, también solicita añadir ese inmueble a la lista de deseos.
3. Si no se solicita continuar en `/listaDeseos` ni se envía un inmueble favorito, el controlador redirige a `/login` después de crear la cuenta.
4. Si el registro incluye un inmueble favorito o `next` es `/listaDeseos`, el controlador autentica al usuario y guarda el contexto de seguridad.
5. Después de la autenticación, redirige a `/listaDeseos` si se incluyó un inmueble favorito; si no, usa la ruta válida indicada por `next` (por defecto, `/`).
6. Si ocurre un error, vuelve a mostrar `Register` con un mensaje.

## ProfileController

- Gestiona la página del perfil y muestra las reservas del usuario autenticado.
- Obtiene el email del usuario autenticado y solicita sus reservas a `ProfileService`.

| Método | Ruta | Vista | Acceso |
|---|---|---|---|
| GET | `/perfil` | `profile` | Usuario autenticado |

La vista muestra las reservas del usuario junto con la dirección y las fechas, el estado activa/inactiva, el pago pagado/pendiente y la primera foto disponible del inmueble. Si no hay reservas, muestra un mensaje indicando que no hay reservas que mostrar.

## PropertyController

- Gestiona la publicación de inmuebles y se comunica con PropertyService para la creación del inmueble
- Se incluye un handleError para poder controlar las excepciones que puedan ocurrir durante el proceso

 | Método | Ruta | Acción |
 |---|---|---|
 | GET | `/publish` | Muestra el formulario `Formulary` |
 | POST | `/publish` | Envía el inmueble a `PropertyService` y redirige a `/` |
 | GET | `/error` | Redirige a `Error` en caso de que surga algún problema |

## Flujo de publicación

 1. El usuario envía el formulario de publicación a `POST /publish`
 2. `PropertyController` recibe los datos como un objeto `Property`
 3. El controlador llama a `PropertyService.crear(property)`
 4. Si la operación termina correctamente, redirige al Home
