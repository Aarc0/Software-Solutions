# Carpeta Service

- Clases encargadas de implementar la lógica de negocio y coordinar las operaciones entre los repositorios.

## UserService

- Gestiona el registro de usuarios y las operaciones de la lista de deseos mediante `UserRepository` y `PropertyRepository`.

| Método | Acción |
|---|---|
| `crear(email, pass, name)` | Registra un usuario con perfil de inquilino por defecto. Requiere que el email no esté vacío ni registrado, codifica la contraseña y guarda el usuario. No valida el formato del email. |
| `crear(email, pass, name, owner, renter)` | Registra el usuario con los perfiles seleccionados. Rechaza campos obligatorios vacíos, emails repetidos y solicitudes sin perfil; codifica la contraseña antes de guardar. |
| `crearConFavorito(email, pass, name, propertyId)` | Crea un usuario con perfil de inquilino y añade el inmueble indicado a su lista de deseos. Lanza una excepción si el identificador de inmueble no es válido o el inmueble no existe. |
| `crearConFavorito(email, pass, name, propertyId, owner, renter)` | Crea el usuario con los perfiles seleccionados y añade el inmueble indicado a su lista de deseos. |
| `obtenerListaDeseos(userId/email)` | Obtiene los inmuebles de la lista de deseos del usuario. |
| `obtenerIdsListaDeseos(email)` | Obtiene los identificadores de los inmuebles favoritos. |
| `agregarAListaDeseos(userId/email, propertyId)` | Añade un inmueble a la lista de deseos. |
| `quitarDeListaDeseos(userId/email, propertyId)` | Quita un inmueble de la lista de deseos. |

El registro codifica la contraseña con el `PasswordEncoder` configurado antes de guardar el usuario.

`CustomUserDetailsService` identifica las cuentas por email. El nombre de usuario guardado en `User.name` es un dato de perfil y no se utiliza para iniciar sesión.

## PropertyService

- Gestiona la creación de propiedades y utiliza `PropertyRepository` para guardarlas y `UserRepository` para buscar al propietario.
- Comprueba que el usuario exista antes de crear la propiedad cuando se identifica mediante su ID o correo electrónico.

| Método | Acción |
|---|---|
| `crear(ownerID, address, type, nightPrice, surface)` | Busca al usuario por su ID, crea la propiedad y la guarda. Si no existe, lanza una excepción. |
| `crear(property)` | Guarda directamente la propiedad recibida. |
| `crear(property, photos)` | Guarda las imágenes recibidas en el directorio configurado, asocia sus rutas a la propiedad y guarda la propiedad con sus fotos. Si no se reciben imágenes, guarda solo la propiedad. |
| `crear(email, address, type, nightPrice, surface)` | Busca al usuario por su correo y delega la creación en el método que recibe su ID. Si no existe, lanza una excepción. |
| `findAll()` / `list()` | Obtiene todos los inmuebles. |
| `search(criteria)` | Busca inmuebles según ciudad, precio, características, prestaciones y fechas. |
| `findById(id)` | Busca un inmueble por identificador. |

### Métodos auxiliares para las fotos

| Método | Acción |
|---|---|
| `imageExtension(photo)` | Comprueba el tipo de contenido de la imagen y devuelve su extensión. Acepta JPEG, PNG, GIF y WebP; si no se puede determinar o no está permitido, lanza una excepción. |
| `deleteUploadedFiles(files, failure)` | Intenta borrar los archivos guardados durante la operación si ocurre un error. Si falla la limpieza, añade el error a la excepción original. |

Las imágenes se guardan en la ruta definida por `app.upload.dir`. En la base de datos se almacena la ruta web `/uploads/<nombre>` asociada a la propiedad, no el contenido de la imagen.

## Flujo de creación

1. Se reciben los datos de la propiedad y la identificación del propietario.
2. `PropertyService` busca al usuario mediante `UserRepository`, si corresponde.
3. Se construye la propiedad con los datos recibidos y el propietario.
4. `PropertyRepository` guarda la propiedad en la base de datos.
5. Se devuelve la propiedad guardada.

## Flujo de publicación con fotos

1. `PropertyService` descarta los archivos vacíos y comprueba el tipo de contenido de cada imagen.
2. Guarda cada imagen con un nombre único en el directorio configurado por `app.upload.dir`.
3. Crea un objeto `Photos` por cada archivo y lo asocia a la propiedad usando la ruta web `/uploads/<nombre>`.
4. `PropertyRepository` guarda la propiedad y sus fotos asociadas.
5. Si ocurre un error durante el guardado, se intenta eliminar los archivos que ya se habían guardado y se propaga la excepción.

## ProfileService

- Consulta las reservas asociadas al usuario autenticado mediante `BookingRepository`.
- Solo devuelve reservas cuando el usuario tiene perfil de inquilino. Si el usuario no existe o no tiene ese perfil, devuelve una lista vacía.

| Método | Acción |
|---|---|
| `findBookingsForUser(email)` | Recupera las reservas del usuario ordenadas por fecha de inicio descendente. La consulta carga el inmueble y sus fotos para mostrarlos en el perfil. |

Si el usuario no existe o no tiene perfil de inquilino, el servicio devuelve una lista vacía.

## BookingService

- Calcula importes y confirma reservas, coordinando `BookingRepository`, `PropertyRepository` y `UserRepository`.

| Método | Acción |
|---|---|
| `findProperty(propertyId)` | Busca el inmueble por identificador. |
| `calculateTotal(propertyId, startDate, endDate)` | Comprueba fechas y disponibilidad y calcula el importe. |
| `calculateTotalForProperty(property, startDate, endDate)` | Calcula el precio según las noches y el precio por noche. |
| `confirmPaidBooking(email, propertyId, startDate, endDate, cancelPolicy)` | Comprueba los datos y guarda una reserva activa y pagada. |

## CustomUserDetailsService

- Busca las cuentas por email y proporciona a Spring Security la contraseña codificada y los perfiles asignados.
