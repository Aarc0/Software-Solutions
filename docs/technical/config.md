# Carpeta Config

- Clases que configuran seguridad, tiempo y acceso a los archivos cargados.

## SecurityConfig

- Define el codificador BCrypt, el gestor de autenticación y el repositorio de contexto de seguridad en sesión.
- Configura el inicio de sesión con email y contraseña y el cierre de sesión.
- Permite `/publish` y `/Formulary` a propietarios, y las reservas y operaciones de lista de deseos a inquilinos. También configura las rutas públicas, CSRF para la consola H2 y el uso de iframe del mismo origen.

## TimeConfig

- Expone un bean `Clock` del sistema con la zona horaria predeterminada.

## UploadWebConfig

- Publica el directorio configurado por `app.upload.dir` (por defecto `uploads`) bajo la ruta web `/uploads/**`.
