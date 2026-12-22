# OBJETIVO

En este archivo se registrará cada una de las decisiones que hayamos tomado como equipo para poder tener una traza de nuestras acciones.

Además de las decisiones también es buena idea que el archivo sirva para reflejar si una decisión fue acertada o incorrecta según a donde nos haya llevado.

# Decisiones pendientes


# Decisiones

 ## TailwindCSS

 **Estado:** Aceptada
 **Fecha:** 1/10/2026

 **Descripción**
 Se ha decidido implementar TailWind css para el desarrollo del frontend por motivos estéticos ya que permite una personalización limpia y cuidada siendo fácil de implementar y trabajar. Además se considera que no modifica ni interfiere con la línea base del proyecto ya que solo se implementa con el objetivo de mejorar la estética de la aplicación.
 Además se ha llevado a cabo porque los **integrantes** con más experiencia en el desarrollo web han usado esta tecnlogía previamente y estan más familiarizados con ella, mientras que los demás al no tener prácticamente experiencia les resulta indiferente aprender algo sobre esta tecnología a aprender sobre css puro

 ## Datos De prueba

 **Estado:** Aceptada
 **Fecha:** 5/10/2026

 **Descripcion**
 Se ha decidido subir al repositorio una clase que inicializa una serie de datos de prueba en la base de datos, de esta manera todos los integrantes tienen la misma información por defecto. De esta manera se pueden testear ciertas funcionalidades. La documentación de la clase `DataInitializer` se encuentra en [docs/technical/domain.md](../technical/domain.md)

 ## Persistencia en la base de datos
 **Estado** Aceptada
 **Fecha** 19/10/2026
 
 **Descripción**
 Se ha decidido cambiar la configuración del archivo application.properties ubicado en la carpeta resources para hacer que la base de datos guarde las entidades creadas, eliminando así la necesidad de tener que estar creando datos de prueba cada vez que se inicializaba la aplicación.
 Con esto ya cada vez que se apague y se encienda la aplicación los datos seguirán guardados en la carpeta [`Software-Solutions/data/DB_Persistance.mv.db`](Software-Solutions/data/DB_Persistance.mv.db).


## Uso de mockito para testing

**Estado** Aceptada
**Fecha** 25/11/2026

**Descripcion**
Se ha decidido usar la librería de Mockito para ayudar a hacer test ya que permite simular objetos y definir el comportamiento esperado de los metodos

## Reflejada la eliminación de reglas

**Estado** Aceptada
**Fecha** 18/12/2026

**Descripción**
Se ha decidido dejar reflejado si se elmina alguna regla del quality-profile que resalten issues en el código en el archivo [AI-03-hito-mantenimiento-calidad.md](../ai/AI-03-hito-mantenimiento-calidad.md)

## Email como identificador de acceso

**Estado:** Aceptada
**Fecha:** 20/12/2026

**Descripción**
Se ha decidido que el inicio de sesión use únicamente el email almacenado en la cuenta. El nombre de usuario sigue siendo un dato de perfil y no se acepta para autenticar.

En el registro se comprueba que el email no esté vacío y que no esté repetido, pero no se valida su formato con una expresión regular. Así se evita mantener esa validación en el servidor y se aceptan los valores no vacíos que el equipo introduzca. El campo del formulario es de texto para que el navegador tampoco aplique una validación de formato.

**Consecuencias**
El formulario de login indica que se debe introducir el email. Las cuentas se siguen identificando por email mediante `UserRepository.findByEmail`; el nombre visible no se usa como credencial. La unicidad del email se mantiene tanto en la comprobación del servicio como en la base de datos.
