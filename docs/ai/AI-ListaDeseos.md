
## Lista de Deseos

### Frontend
 - Estructura base de la vista (Wishlist): Se le ha solicitado que generara un esquema inicial tomando como referencia la estética y la arquitectura visual de la página de inicio (Home). Con ello, se ha obtenido una estructura base o «esqueleto» sobre la cual se ha podido comenzar a desarrollar la interfaz de usuario (frontend).
 
 - Enrutamiento y navegación: Se ha requerido la asistencia del agente para implementar la vinculación entre la vista Home y la nueva página de lista de deseos, garantizando que, al interactuar con el botón habilitado en la página principal, se efectúe correctamente la transición y renderizado de dicha vista.

 - Se le ha pedido ayuda al agente en el desarrollo de código para enlazar los datos recogidos de la base de datos sobre los usuarios con cada una de las listas de deseos de cada usuario, todo el código desarrollado ha sido supervisado, probado y testeado antes de haber sido subido al git para evitar que pudiera causar errores o incompatibilidades.
 
 - Se le ha pedido ayuda al agente en el desarrollo de código de los test para probar las funcionalidades de la lista de deseos.
 
 ### Test
Se le ha solicitado al agente que creara diversos test para la comprobación de las funcionalidades aplicadas en la rama feat/34-Lista-Deseos. Se han creado 15 test distintos que han dado 0 fallos, 0 errores y 0 saltos. Para comprobar que los test fueran funcionales y no tuvieran errores se han provocado fallos a proposito en el código, concretamente en UserService.java donde se ha comentado la linea de user_repo.save(user);
Tras esto se ha obtenido como resultado en los test 15 test ejecutados, 1 fallo, 0 errores, 0 saltos, pudiendo afirmar de esta forma que los test son funcionales y obtienen salidas realistas.
