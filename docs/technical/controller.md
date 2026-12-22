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
 | GET | `/List` | `List`, con criterios de búsqueda y lista de deseos |
 | GET | `/listaDeseos` | Muestra la lista de deseos del usuario autenticado |

En el registro, el formulario envía el nombre de usuario, el email, la contraseña, su confirmación y uno o más perfiles (`OWNER`, `RENTER`). El email debe estar presente y no repetirse, pero no se valida su formato. También se incluye el token CSRF y se pueden enviar `next` y `favoritePropertyId` cuando el usuario llega desde la lista de deseos.

El formulario de inicio de sesión identifica al usuario únicamente por email. El nombre de usuario se conserva como dato de perfil y no sirve como identificador de acceso.

## Flujo de registro

1. El usuario envía el formulario a `POST /Register`.
2. `HomeController` comprueba que los campos obligatorios estén completos, que las contraseñas coincidan y que los perfiles sean válidos; no aplica una expresión regular al email.
3. `UserService` rechaza emails vacíos o repetidos, codifica la contraseña y guarda los perfiles elegidos.
4. Si se recibió un `favoritePropertyId`, también añade ese inmueble a la lista de deseos. Si `next` es `/listaDeseos` o se envía un inmueble favorito, el controlador autentica al usuario y guarda el contexto de seguridad.
5. El registro normal redirige a `/`; el flujo de lista de deseos autenticado regresa a `/listaDeseos`.
6. Si ocurre un error de validación o el email ya está registrado, vuelve a mostrar `Register` con un mensaje.

## ProfileController

- Gestiona la página del perfil y muestra las reservas del usuario autenticado.
- Obtiene el email del usuario autenticado y solicita sus reservas a `ProfileService`.

| Método | Ruta | Vista | Acceso |
|---|---|---|---|
| GET | `/perfil` | `profile` | Usuario autenticado |

La vista muestra las reservas del usuario junto con la dirección y las fechas, el estado activa/inactiva, el pago pagado/pendiente y la primera foto disponible del inmueble. Si no hay reservas, muestra un mensaje indicando que no hay reservas que mostrar.

## BookingController

- Presenta el formulario de reserva, calcula el total y confirma la reserva tras validar los datos de pago.

| Método | Ruta | Vista / acción |
|---|---|---|
| GET | `/reservar/{propertyId}` | `reservation` |
| POST | `/reservar/pago` | Calcula el total y muestra `payment` |
| POST | `/reservar/confirmar` | Confirma la reserva y redirige a `/perfil` |

## PropertyController

- Gestiona la publicación de inmuebles y se comunica con PropertyService para la creación del inmueble
- Se incluye un handleError para poder controlar las excepciones que puedan ocurrir durante el proceso

 | Método | Ruta | Acción |
 |---|---|---|
 | GET | `/publish` | Muestra el formulario `Formulary` |
 | POST | `/publish` | Envía el inmueble a `PropertyService` y redirige a `/` |
 | GET | `/property/{id}` | Muestra `PropertyDetail`; si no existe redirige a `/List` |
 | POST | `/properties/{id}/wishlist` | Añade el inmueble a favoritos |
 | POST | `/properties/{id}/wishlist/remove` | Quita el inmueble de favoritos |

El manejador de excepciones registra el error y muestra la vista `error`.

## Flujo de publicación

 1. El usuario envía el formulario de publicación a `POST /publish`
 2. `PropertyController` recibe el inmueble y, opcionalmente, fotos.
 3. El controlador llama a `PropertyService.crear(property, fotos)`.
 4. Si la operación termina correctamente, redirige al Home
