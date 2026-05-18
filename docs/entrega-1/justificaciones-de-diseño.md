# Diagrama de Clases  

## Diagrama de Clases de Donaciones  
  
<img width="2061" height="985" alt="DiagramaDeClasesDonacionesCorregido" src="https://github.com/user-attachments/assets/efb9480c-3e74-497f-9d43-53afd4acc97c" />


---

## Diagrama de Clases de Notificaciones

<img width="1149" height="323" alt="DiagramaDeClasesNotificaciones" src="https://github.com/user-attachments/assets/b5c96870-4f3b-4087-a0f5-06ce6e1bc657" />  

---

# Justificaciones de Diseño

## Persona donante
- Al solo haber personas jurídicas y humanas, no nos interesa agregar otro tipo de persona, es decir, somos conscientes de que no podemos crear un nuevo tipo de persona en tiempo de ejecución, pero esto nunca pasaría, ya que no existen más tipos.
- Se elige la implementación de una clase padre abstracta `PersonaDonante`, la cual tiene como clases hijas a `PersonaHumana` y `PersonaJuridica` con el fin de que se pueda tratar de forma polimórfica a cualquier donante, ya que comparten métodos y lógica de negocio. Si hubiésemos optado la implementación de una interfaz, tendríamos que reescribir la misma lógica por duplicado. La particularidad de que sea abstracta se debe a que no existen donantes que no sean humanos o jurídicos, así que no se debe instanciar y además nos permite incluir algunos atributos en común.
- El documento puede estar dado por DNI o CUIT, según el archivo de importación masiva. Pensamos que podían ocurrir dos situaciones:
  - ¿Qué pasaría si se agregara un tipo de documento nuevo?  
  - ¿Qué pasaría si una persona quisiera registrarse a través de otro tipo de documento?  
Ante estas preguntas, decidimos que dentro de la clase padre, haya un atributo “documento” de tipo “Documento”, el cual está definido como una clase. Esta tiene los atributos “tipoDocumento” y “valor”, cuyo tipo de dato es `TipoDocumento` y “String” respectivamente. La primera es un “enum” con DNI y CUIT. Mientras que la segunda es el valor explícito.
- Para la edad de la persona humana, se optó por definir una clase `Edad`. Esta clase verifica si el valor de la edad es positivo. Si fuese negativo, sería un error, ya que la edad nunca puede ser negativa.
- Modelado de `Representante`: A nivel de nuestro sistema, la persona representante solo es aquella que ingresa en nombre de la persona jurídica, por lo que no nos interesa contemplarla como persona donante, sino como una persona a la que contactar frente a cuestiones relacionadas a la persona jurídica, entonces la vamos hacer completamente ajena a la clase de persona humana, la cual es una persona donante.
- En la gestión de donantes se trabaja con muchos tipos de `DTOs` (CreateHumanaRequest, UpdateJuridicaRequest, DonanteImportado, DonanteResponse, etc.). Entonces, para mantener un alto polimorfismo en los métodos y alto nivel de cohesión en el servicio de donantes, se optó por implementar un mapper, una clase que su único propósito es parsear DTOs a entidades y viceversa. Esto nos permite por ejemplo tener un solo método `crear()` que, mediante el mapper, se adapta a cualquier DTO que le llegue, parseando a la entidad de PersonaDonante con el llamado de `mapper.toEntity(dto)`.
  
## Representante
- Si bien sólo se menciona que se sabe el medio de contacto del representante, consideramos que es necesario agregar como mínimo los atributos de nombre y apellido, ya que no tendría sentido contactar a alguien que no sabes quien es, y así también poder saber quien está representando a la persona jurídica. Además, si solo se supiera el medio de contacto, no habría ninguna diferencia entre `MedioContacto` y `Representante`, se podría modelar la lista de representantes como una lista de medios de contacto, lo cual no tiene sentido porque ya hay un atributo de lista de medios de contacto, por ende, se debe establecer una diferencia entre medio de contacto y representante. A su vez, no consideramos que afecte negativamente al sistema tener esta información extra.
  
## EntidadBeneficiaria y necesidades
- A pesar de que persona jurídica y entidad beneficiaria compartan atributos, ya que, una entidad beneficiaria ES por definición una persona jurídica, sus comportamientos serían completamente diferentes y sus interacciones con el sistema son muy distintas. Es por esto que se decidio NO establecer una relacion de herencia entre estas clases.
- En la clase necesidades, tenemos la interfaz `TipoNecesidadEstrategia` la cual es implementada por `NecesidadRecurrente` y `NecesidadExtraordinaria`, con esto asumimos que no se van a agregar nuevos tipos de necesidad en tiempo de ejecución y que las necesidades extraordinarias asumen cualquier tipo de necesidad que surja por otro motivo.
  - ¿Qué pasa si aparece un nuevo tipo de necesidad?
  - En ese caso se crea una clase que implemente la interfaz con su lógica particular.
- Usamos un `NecesidadResponseDto` y una `EntidadResponseDto` que abarcan todas los posibles response de los métodos de gestion de entidades y necesidades.
- Al momento de trabajar con las necesidades de las entidades, vimos que el `EntidadService` tenia que encargarse de gestionar tanto necesidades como entidades. Entonces decidimos crear un `NecesidadService` que solo es instanciada por EntidadService para el manejo de las necesidades. Tenemos en cuenta que esto tiene un alto acoplamiento entre necesidades y entidades, pero ganamos cohesión, ya que, la entidad beneficiaria solo se encarga de la gestión de entidades y si se necesita trabajar con Necesidades, lo delega al NecesidadService.
- Las necesidades dependen de la entidad beneficiaria, no tiene sentido su existencia por sí sola, entonces por cascada se guardan en `EntidadBeneficiariaRepositorio`. Otra alternativa es tener un repositorio para cada servicio, en caso de que el administrador necesite filtrar necesidades y no necesariamente por entidad.

## Donaciones, Carga Única y Segmentación Interna
- En nuestro sistema, `Donación` es la mínima unidad indivisible la cual resultara del proceso de segmentación interna, consiste en la lista de `itemBienes` asociadas a esta las cuales agrupamos según el criterio correspondiente. Nuestros criterios de agrupamiento consisten en los siguientes: En caso de bienes perecederos, se agrupa por subcategoría y fecha de vencimiento; en caso de bienes con estado de uso, nos interesa agrupar por subcategoría y estado; y en casos genéricos, agrupamos solo por subcategoría. Esta decisión se realiza en base del máximo aprovechamiento de recursos. Ejemplo: Si agrupo dos alimentos con la misma subcategoría pero diferente fecha de vencimiento, si uno de estos se vence, la donación entera se considera como vencida, ya que esta es indivisible.
- El procesamiento de donaciones comienza con la recepción de una lista de `ItemBien` asociados a una carga única, cuyos elementos agrupamos en una lista de donaciones independientes e indivisibles según el criterio previamente explicado (lógica de negocio de segmentación). La entidad `CargaUnica` se encarga de realizar la segmentación bajo esta lógica y devolver la lista de donaciones.

## Categoria y Subcategoria
- Justificación de `subCategoría`: Nos interesa tener en cuenta la subcategoría primero, y a partir de esto, le atribuimos su categoría, ya que la clasificación de los bienes es mediante agrupación de subcategorías como unidad mínima, sumando la condición de agrupación extra explicada en segmentación interna. Esta condición de agrupación extra está asociada en una etiqueta enum de la categoría (PERECIBLE, UTILIZABLE GENERICO), para poder ser reconocida de forma externa. La razón por la que esta etiqueta se asocia a categoría es que a fines prácticos: todo alimento es perecible, toda ropa/inmobiliaria tiene estado de uso, etc. Es decir, esta subclasificación está ligada específicamente a la categoría del bien
- El estado particular atribuido a su estado de uso o fecha de vencimiento es delegado en la interfaz condiciónDeEstado desarrollada más adelante, esto se debe a que buscamos que las instancias de categoría y subcategoría sean instancias globales a las que cada bien pueda apuntar de forma uniforme, y luego delegar sus particularidades al bien en sí. Es decir, el concepto de una categoría alimento, considerada perecible, y una subcategoría fideo que es un alimento, existe de forma global, luego la fecha de vencimiento particular de cada objeto es delegada en la interfaz previamente mencionada. Si estas particularidades fueran puestas en categoría o subcategoría, tendríamos que levantar una instancia de estas por cada discrepancia.

## Bien
- La clase Bien es concreta y tiene como atributo (composición) una interfaz llamada `condicionDeEstado` para verificar las particularidades del bien asociadas a fecha de vencimiento o estado de uso para poder realizar la segmentación interna. La segmentación de bienes se realiza mediante llaves de agrupación, en caso de perecedero, la llave es `SUBCATEGORIA/FECHA_VENCIMIENTO`, en caso de bienes utilizables, `SUBCATEGORIA/ESTADO_USO`, y en casos genéricos, solo será `SUBCATEGORIA`, el armado de estas llaves se realiza dependiendo de la interfaz implementada, mediante el método `obtenerClaveAgrupacion()` implementado por el `Bien`. Además, esta interfaz cuenta con el método `verificarEstado()`, que nos informa si el bien es apto para donar, dependiendo de si es perecedero, o si nos importa su estado de uso. De forma que nos devuelve un booleano para verificar si está vencido, está roto, o si esta verificación no nos importa (para tal caso devuelve siempre true)

## Importador
- A la hora de establecer el balance entre simplicidad y flexibilidad del importador se decidió inclinarse más por el lado de la simplicidad, esto significa que, frente a modificaciones en el input de CSV propuesto en el enunciado, se debería actualizar el código para que siga funcionando. Esto es así ya que nos adherimos a los principios de `KISS` y `YAGNI`, prefiriendo así un código limpio, simple y funcional, sin exceso de lógica, pero que es lo suficientemente escalable para, en un futuro, ser modificado y soportar nuevos requerimientos.
- Basándonos en el ejemplo de CSV propuesto se decidió asumir, por ahora, que todos los nombres de personas humanas sólo poseen un nombre y un apellido. Asumimos esto ya que considerar todas las posibles combinaciones sería exageradamente complejo y engorroso a nivel codigo. Esta complejidad se encuentra en que la única forma de separar nombre y apellido es el espacio entre ellos, pero pueden ocurrir casos de apellidos compuestos de múltiples palabras (ej. Gómez de la Serna), varios nombres, combinaciones de 2 nombres y 2 apellidos, etc. Aun asi, esto podria ser modificado en un futuro.
- El importador se abstrae de toda lógica de creación/actualización de donantes, solo extrae la información, crea el DTO correspondiente y se lo envía al servicio de donantes, el cual se encarga de procesar y trabajar la información para que le sea útil.
  
## Notificaciones y medios de contacto
- El medio de contacto es una entidad que se usa tanto en el módulo de donaciones como en el de notificaciones, entonces, para no romper el desacoplamiento entre módulos, decidimos optar por separar la entidad de medio de contacto (con sus atributos) de su comportamiento (implementado con el patrón strategy). Esto lo logramos teniendo una clase `MedioContacto` con dos atributos: valor (numero de telefono o mail) y tipo (un enum con CORREO, SMS y WHATSAPP) en el módulo de donaciones. Y el comportamiento del medio de contacto se encuentra en la interfaz `MedioContactoEstrategia` dentro del módulo de notificaciones, en donde cada tipo de medio es una clase que implementa esa interfaz y define su comportamiento de contactar (ej. CorreoEstrategia). De esta forma, en las donaciones el medio de contacto es solo información y en las notificaciones es comportamiento.
- Para mantener un seguimiento de las notificaciones se tomó la decisión de, a partir de la clase Notificacion, instanciar una notificación cada vez que se envíe un mensaje, asignando un id único, un destinatario, un mensaje, y un estado (pendiente, completada o fallida).

---

# Diagrama de Casos de Uso

<img width="830" height="685" alt="Diseno_de_Sistemas_de_Informacion-_Grupo_10_-_Diagrama_de_Casos_de_Uso_corregido drawio" src="https://github.com/user-attachments/assets/55c344a4-07f3-4e13-9fa7-7f6ec60055b4" />

---

- Asumimos que solo el administrador puede registrar usuarios, ya sean entidades beneficiarias o donantes. 
- Asumimos que iniciar sesión es precondición para el ingreso al sistema

---  

# Diagrama de Despliegue

<img width="1347" height="731" alt="Diagrama de Despliegue Inicial" src="https://github.com/user-attachments/assets/4253a870-a07d-4015-a936-8e9dddca8377" />  

--- 
  
- Para el diagrama de despliegue decidimos adherirnos al diagrama presentado en el enunciado del trabajo práctico como base. Ya que, a pesar de no estar completo y requerir seguimiento para las siguientes entregas, nos pareció que brinda correctamente una vision general de los diversos elementos que forman parte de este sistema y no necesita mayor remodelamiento para esta primera instancia, teniendo en cuenta de que solo contamos con dos primeras implementaciones de los servicios de donaciones y notificaciones.  
  Claramente esto puede estar sujeto a cambios en las entregas siguientes, pero, al no tener planteadas las arquitecturas de los demás servicios, así como de nuestro backend y fronend, no habría forma precisa para poder preveer esto.  
- En conclusion, el diagrama lo consideramos correcto porque capta la idea principal del TP: una arquitectura distribuida en servicios. El esquema muestra de forma sencilla la "foto final" de cómo interactuarán el cliente web, las distintas APIs del backend y la base de datos.

---

# Video mostrando Bocetos de Interfaz de Usuario

https://www.youtube.com/watch?v=3FF9xIjXhUc 

---

# Pregunta de discusión
### ¿Un modelo de dominio rico es una inversión necesaria para capturar la complejidad del negocio o una sobreingeniería innecesaria frente a un modelo anémico más simple?
- Depende del contexto. La realidad es que implementar un dominio rico para un dominio que no es tan complejo no necesariamente es la mejor opción. Lo mejor siempre es aplicar lo correcto para lo que se pide y no querer crear un sistema muy elaborado para algo tan sencillo. Lo importante es que se pueda resolver el problema de forma eficiente. La implementación del sistema tiene que estar en función del problema, y no al revés.

# Correcciones Post Entrega 1

## Donaciones
- Cambiamos los nombres de ‘Donación’ y ‘CargaUnica’ por ‘DonacionSegmentada’ y ‘LoteDeDonacion’ respectivamente
- Reemplazar String foto por clase Foto en Bien De esta forma, se podrían registrar más atributos, como la descripción de la foto. A nivel Frontend,
  esto es un paso previo que podemos dar hacia la entrega correspondiente.
- Cambiar IDs por las entidades en el diagrama: Al estar en el paradigma de objetos, no nos interesa tener identificadores cuando podemos pasar el
  objeto entero como referencia. Esto se debe cambiar tanto en ‘DonacionSegmentada’ con ‘Donante’ como en ‘LoteDeDonacion’ con ‘Donante’.
- Reemplazo de la Strategy Condicion de Estado en cambio de utilizar campos nulleables y metodos con condicionales : Es una forma de simplificar el modelado actual. Dependería de si nos interesa agregar nuevos tipos de
  bienes al sistema, ya que esto implicaría agregar aún más. Por el momento, como comentaron en consultas previas, no habría más tipos de bienes.
- Agregar fecha de donación a  LoteDonacion: Facilita enormemente el almacenamiento de las donaciones al crearlas respecto a la implementación
  actual.
- Agregar historial de estados de la donación Segmentada : Se agrego una colección que contenga el estado junto a la fecha de inicio y fecha de fin.
  Recordar la importancia de la trazabilidad en este sistema.
- Agregar atributo de necesidad a la donación: La donación debe tener referencia a qué necesidad satisface cuando es asignada. Podría ser nullable
  hasta que sea asignada a una entidad. 
- Se opto por no agregar el atributo unidad de medida a ItemBien: Ya que la subcategoria deberia ser la unidad minima de categorizacion, por lo que no 
  habria un caso donde dos bienes diferentes (como leche y quesocrema) compartan subcategoria de forma que habria que diferenciar por unidad de medida
- Se añade una entidad que controle la Segmentacion de Donaciones: Siguiendo un modelo de dominio rico, se opto por modelar una entidad 
  que se encargue de realizar esta funcion que estaba previamente implementada en el service.
- Cambiamos el planteo de necesidades, habíamos tenido en cuenta una interface necesidadEstrategia con clases de necesidadRecurrente y necesidadExtraordinaria que la implementaban, pero como nos dijeron en la entrega, esto resultaba demasiado para solo tener un método implementado. 
- Planteamos diferentes alternativas de modelado, pero optamos por usar el atributo nulleable periodo dentro de la clase necesidad. El método esRecurrente() va a permitir que sepamos que tipo de necesidad es mediante este nuevo atributo.
- Agregamos los atributos cantidad objetivo y cantidad recibida para poder verificar si es que la necesidad está satisfecha.
- En cuanto a la clase de entidad beneficiaria quitamos a la lista de necesidades, ya que ahora no sería necesario, la necesidad es quien conoce a su entidad.
- La unidad de medida se trasladó de la subcategoría al Bien, para evitar que cada donacionSegmentada tenga una misma subcategoría con distintas unidades de medida
- La relacion bidireccional entre subcategoría y categoría se rompió ya que no era necesaria, no obstante, queda pendiente de cambio si se ve necesario en un futuro.
- El segmentador recibe el LoteDeDonación entero para evitar pasar parametros por separado innecesariamente.
- El LoteDeDonacion conoce sus donaciones segmentadas y las donaciones segmentadas conocen el LoteDeDonacion original.
- La Donacion ya no conoce a los donantes ya que conoce al LoteDeDonacion (quien conoce ya al donante).
- La necesidad no posee atributo de cantidadRecibida, lo recibe por parámetro en el método 'estaSatisfecha', de forma tal que eso se calcula previamente en el intercambio de información en los servicios correspondientes.

## Notificaciones:
- Se reemplaza el atributo de Destino (el cual era un string) por una clase Destinatario, el cual es matcheado con una instancia de
PersonaHumana, PersonaJuridica, EntidadBenificiaria, mediante la referencia, esta referencia representa el Identificador correspondiente a 
que entidad en especifico, es decir puede haber "EntidadBeneficiaria1" y un "Donante1", por lo que para evitar choques de referencias
a estas clases.
- Reemplazamos el campo de EstadoDeNotificacion por una lista que representa el historial de las notificaciones, con una fecha
asignada y una fecha de Fin.
- Se agrega la clase MedioDeContacto, el cual a partir de su atributo TipoMedioDeContacto, haces una conexion con el atributo
CanalDeContacto del usuario en cuestion.