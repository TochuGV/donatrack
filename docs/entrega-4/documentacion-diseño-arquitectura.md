# Documentación de Diseño y Arquitectura de Software

## Diagramas de Arquitectura

### Diagrama de Despliegue

<img width="1376" height="1057" alt="DespliegueActualizado" src="https://github.com/user-attachments/assets/eac948ab-335e-42ef-a49a-c52df2df39aa" />

---

## Modelado de Datos

### Diagrama de Entidad-Relación de Donaciones

<img width="1931" height="1761" alt="image" src="https://github.com/user-attachments/assets/7740adae-69d1-4479-9568-62e897a4a8bc" />

---

### Diagrama de Entidad-Relación de Notificaciones

<img width="688" height="417" alt="image" src="https://github.com/user-attachments/assets/ea3828bd-e0d0-451a-9979-41e5e7547976" />

---

### Diagrama de Entidad-Relación de Incentivos

<img width="2055" height="1101" alt="image" src="https://github.com/user-attachments/assets/d00d08bc-0af9-4a5e-aec6-60009dd66c74" />

---

## Modelado del Dominio
Se adjuntan diagramas que fueron modificados para esta entrega (todos menos notificaciones).

### Diagrama de Clases de Donaciones

<img width="3535" height="2171" alt="image" src="https://github.com/user-attachments/assets/e6e2a902-b834-481f-b3f8-92614467713c" />

---

### Diagrama de Clases de Incentivos

<img width="3312" height="1504" alt="image" src="https://github.com/user-attachments/assets/6bde05f9-f16d-4663-a96f-46ac34549ab6" />

---

### Diagrama de Clases de Logistica

<img width="2499" height="2228" alt="image" src="https://github.com/user-attachments/assets/012595f8-0e63-4443-887b-934d6e54896f" />

---

## Justificaciones de diseño y modelado de datos

---

### Consideraciones del Diseño Relacional

#### Decisiones sobre FetchType
Si vos no escribís el atributo fetch, JPA usa estos valores por defecto:
- Para @OneToMany y @ManyToMany: El defecto es LAZY. (Asume que son listas largas y prefiere no traerlas).
- Para @ManyToOne y @OneToOne: El defecto es EAGER. (Asume que al ser un solo objeto relacionado).

El criterio que decidimos tomar para las relaciones entre entidades es dejar la mayoría de los fetchType en LAZY a menos que tengamos absoluta certeza de que siempre se va a necesitar los datos de la entidad relacionada al consultar la entidad principal. Esto es así incluso para relaciones de @ManyToOne y @OneToOne, ya que aunque se trate de una composición de una sola tabla se estarían duplicando las consultas a realizar en la mayoría de los casos, incluso cuando no se necesiten los datos de la otra tabla. Es decir, si se hace un findAll de 100 subcategorías también se estarían haciendo otras 100 consultas para popular el atributo de la categoría relacionada.

Aun así, puede haber casos en donde, tal y como se mencionó, en donde se sabe que siempre se van a necesitar los datos de la otra tabla y entonces si es mas performante utilizar EAGER, ya que para consultas individuales como findById, EAGER, permite unificar todo en una sola consulta, mientras que LAZY haría una consulta adicional por cada atributo referenciado al momento de acceder a sus datos.
Tomando este criterio logramos maximizar la performance lo más posible, aminorando este riesgo en los peores escenarios posibles.

#### Tipos de Cascade
En cuanto a las relaciones entre objetos padre e hijo, para la mayoría de estos casos se optó por una relación de Cascade All, ya que para la mayoría de estos casos, nos interesa que todas las operaciones aplicadas sobre un objeto padre se apliquen por igual al hijo, ya sea guardado o de eliminación, para persistir aquellos hijos que poseen una tabla aparte y eliminarlos ya que no nos interesa persistirlos mas alla del tiempo de vida de su padre. Es decir, en todo caso donde la existencia de una entidad hijo no tenga sentido sin la entidad de su padre apuntamos a utilizar este criterio.

Se utilizó CascadeType.PERSIST y no ALL en la relación ManyToOne entre Notificación y Destinatario dado a que, por ejemplo, al eliminar una notificación, no deseamos propagar esta acción hacia su destinatario, puesto que se trata de una entidad independiente y que se presupone mucho más longeva en su ciclo de vida dentro del sistema.
Para el caso de la donación segmentada y sus bienes asociados ocurre exactamente lo mismo, puesto que la donación segmentada no es más que una división lógica del sistema para asignar las donaciones, mientras que el lote de donación es la donación real y física que el donante realizó. Por esta razón, los items deben persistirse.

#### Uso de la notación orphanRemoval
La notación orphanRemoval = true implica que en cuanto un padre deja de referenciar a su objeto hijo, este último es automáticamente eliminado por Hibernate, como para la mayoría de casos no nos interesa persistir un hijo más allá de la relación que tiene con su padre, este valor se mantiene así. Por ejemplo, los registros de estado, medios de contacto (si eliminamos al donante no nos interesan sus contactos), etc.


#### Relaciones 1 a 1
Para los casos que nos encontramos con relaciones 1 a 1 entre dos entidades de dominio donde el tiempo de vida de una depende de la otra, esta primera es embebida mediante la notación @Embedded, y su entidad de dominio correspondiente se le agrega la notación Embebable, incluyendo todos sus atributos, un ejemplo de esto es la clase de dominio Foto que es embebida dentro de la clase Bien, de forma que al mapear esta última a entidad persistente, se le agregan los atributos de la foto, sin embargo nos encontramos casos donde puede que queramos embeber múltiples atributos de la misma clase, lo que conlleva atributos de nombres repetidos, un ejemplo de esto es alto/ancho/largo/peso en Bien,estos se embeben con AttributeOverrides: Por cada medida en el bien se embeben los 2 atributos valor y unidad de medida. El problema surge que en dominio estas 4 medidas son de la misma clase, por lo que al embeberlas, el bien tendría 8 atributos de mismo nombre, por lo que se utiliza la funcionalidad de AttributeOverrides para que cada atributo pueda tener un nombre diferente.

#### Decisión de la single table para la interfaz Regla (transformada en clase abstracta)
Debido a la existencia de la interfaz Regla con clases stateful que la implementan se tomó la decisión de transformarla en una clase abstracta para poder proceder con el mapeado a datos.
Primeramente, una de las clases que implementaba la interfaz, ReglaHábilDonador es stateless dado a que la lógica estaba delegada en la clase Progreso. No obstante, el resto de clases concretas que implementaban la antigua interfaz son stateful. Así que, decidimos utilizar una de las estrategias de mapeo de herencia. Como la CategoríaDonada y la Misión requieren referenciar a la regla de forma polimórfica sin saber de antemano de qué tipo concreto son, Mapped Superclass no nos permitiría hacer esto y llevaría a un diseño de esas entidades empeorado (con un atributo por cada tipo de regla, por ejemplo). La opción de Table Per Class también se descarta por el mismo problema con la FK. Por último, Joined también se descarta, si bien no tiene este tema con la FK, obliga a que exista una tabla para una entidad stateless como lo es ReglaHábilDonador y realizar JOIN a una tabla vacía carece de sentido. Así que, finalmente, Single Table nos resuelve los problemas que tuvimos, incluso mejora la performance al evitar los joins. Además al ser, bajo este contexto, pocos atributos específicos de cada clase hija, no se genera una tabla con tantas columnas nulas.

#### Relacion ManyToMany: Entidad intermedia MisionPorCategoria
Es un caso en donde se rompió una relación ManyToMany para crear una tabla intermedia, ya que una Categoría tiene muchas Misiones y una misma Misión puede estar asociada a muchas Categorías diferentes.
A esta tabla intermedia se le agregó un atributo “posición” para indicar la ubicación de la misión dentro de la categoría (ya que importa el orden en el que son cumplidas). Este atributo se implementa con la anotación @OrderColumn(name = "posicion"), la cual permite generar un atributo que se relaciona directamente con el indexado de la lista que se está referenciando. Por ende, al ser un atributo completamente manejado por funcionalidades internas de Hibernate, no hace falta crear una entidad de dominio MisionPorCategoria, es decir, no tiene atributos que requieran lógica específica en código.
Además que al ser una entidad intermedia para partir la relación de ManyToMany entre Misión y Categoría, se utilizan las Foreign Key de ambas como Primary Key de esta entidad, ya que no depende de una id propia o de solo una de las dos entidades que une, sino de la combinación de ambas.

#### Uso de campos nulleables
- En donaciones
    - MedioContacto con personaHumana y personaJuridica (además de esPreferido)
    - LoteDeDonacion con personaHumana y personaJuridica
    - Representante con personaJuridica y entidadBeneficiaria

En el caso de persona humana y jurídica con LoteDeDonacion y MedioContacto, ambos se deben a una relación de ManyToOne con las personas, que de por sí se encuentran fragmentadas en dos (jurídicas y humanas) en nuestro servicio de donaciones dada su naturaleza. Por esto mismo, es necesario tener una FK a cada tipificación de persona, dejando en uso una sola de ellas y dejando en NULL a la restante. Lo mismo ya ocurría con el lote de donación a nivel dominio, ya que era necesario conocer al donante del mismo. Es decir, nos atenemos a la lógica decidida a nivel dominio,
En el caso de representante, sucede algo extremadamente similar, puesto que tanto la persona jurídica como la entidad beneficiaria tienen representantes, por lo tanto, para evitar crear dos entidades cuya distinción en atributos y funcionalidad es absolutamente nula (y por lo tanto, dos tablas), se decidió aunar a todos ellos en la misma tabla. Al fin y al cabo, el representante realiza exactamente la misma labor para ambas entidades y almacena la misma información respecto también del sistema.

#### PK compuesta de Donante en Incentivos Service
En este caso, al estar persistiendo una entidad que nos pasa el servicio de donantes, se presenta que un donante puede ser tanto humano o jurídico, y que estos se guardan en repos separados, por lo que dos donantes pueden compartir ID al ser de tipos diferentes, debido a esto, decidimos que a la hora de guardarlos en Incentivos nos basamos en la combinación de su ID y su tipo de donante como clave principal para distinguirlos entre sí, en lugar de agregar un atributo Id como clave principal que podría terminar siendo redundante.

---

### Servicio de Logística

#### Persistencia

**Intercambio del tipo de dato de ID:** Hasta el momento, se venía trabajando únicamente con el tipo de dato Long para los identificadores, pero se tuvo que pasar al tipo de dato ObjectId, propio de MongoDB. Esto hizo que tuviéramos que modificar las tres entidades centrales del dominio, y por ende, todo el flujo de comunicación con el microservicio (Controller → Service → Repository) y también el envío de eventos.

Hay 4 entidades principales en este servicio:
- Camión
- Entrega
- Ruta
- RequestIdRuta: Esta se agregó en esta entrega para persistir cada petición que se guarda como respuesta al conectarse al webhook. Es una buena forma de otorgarle resiliencia al sistema, ya que se persiste esta información y en caso de que se caiga el sistema cuando ya se conectó al webhook tiene la información necesaria para poder generar las rutas de forma manual vía Pull-Based. Tiene como atributos:
    - id (requestId): STRING
    - Lista de historial de estados: RegistroEstadoRequestIdRuta
        - Estado: PENDIENTE/PROCESADA/FALLIDA
        - Fecha de realizacion

A la hora de referenciar el camión asociado a una ruta o una entrega vinculada a una parada en particular, se utiliza ‘@Reference(idOnly = true)’. De esta forma, solo se guarda el ID como referencia y no todo el objeto embebido. El servicio permite obtener una ruta por una entrega o por un camión.

Se agregó un constructor vacío en todas las entidades, ya que MongoDB necesita uno para tener como molde a la hora de crear la estructura documental. Para eso, se agregó ‘@NoArgsConstructor(access = AccessLevel.PROTECTED)’. Se eligió que sea protegido para que las clases externas a esta no puedan instanciar dicha clase sin atributos, deberían usar el constructor declarado manualmente.

#### Polling de forma manual para las peticiones al generador de rutas:

Una vez al día, además de generar las rutas, se hace previamente a esto (en el mismo crontask) la revisión de las solicitudes que quedaron pendientes y no fueron procesadas, marcándose como fallidas. De esta forma, nuestro sistema se mantiene en un estado consistente y podemos hacer una auditoría del funcionamiento de las solicitudes respecto a la API externa, garantizando un menor acoplamiento, especialmente respecto de los posibles fallos de este sistema externo. Por ende, tomando la decisión de que una requestId solo se considerará como “Pendiente” durante el día que fue realizada, al día siguiente ya se considera fallida. Esto evita que se empiecen a acumular request pendientes sin ningún tipo de limitación del concepto pendiente, es decir, no tendría sentido considerar pendiente una requests de hace 2 meses por ejemplo.
Entonces, el polling manual contemplara todas las request pendientes de ese día, logrando evitar solicitudes duplicadas por request viejas. A su vez, las request fallidas persisten por razones de auditoría y, como un caso más particular, se permite realizar un polling de alguna requestId fallida.
En cuanto a las entregas que su request pasó a fallida, aun así serán contempladas y consultadas nuevamente al siguiente día gracias al manejo de estados de las entregas, en donde hasta que no responda la API externa se mantienen en estado PENDIENTE. Como lo primero que se hace en la ejecución diaria del cron es consultar las entregas en dicho estado ya serían contempladas con prioridad ahí, y generando su nueva requestId pendiente.
A su vez, se podría implementar alguna lógica de cuanto tiempo pueden persistir las requestId en estado fallida en la base de datos, logrando un mejor y más eficiente manejo de espacio de nuestra base de datos.
Finalmente, además del estado PENDIENTE y FALLIDA, está el estado REALIZADA, el cual se da cuando una requestId cumple su objetivo de generar la ruta e instanciarla en nuestro sistema.

---

## Pregunta de Discusión

### ¿El uso de una base de datos NoSQL en el Servicio de Logística es una decisión técnica acertada por la naturaleza de los datos, o una elección innecesaria frente a la robustez de un modelo relacional?

Para nosotros es una decisión técnica acertada que se justifica porque ciertas entidades como Ruta y Entrega contienen listados anidados como paradas e historial de estados, respectivamente. Al persistir estas estructuras de forma embebida en un único documento, se elimina la necesidad de realizar múltiples operaciones de tipo JOIN para reconstruir el estado de un envío, priorizando el rendimiento de consulta por sobre la normalización estricta de un modelo relacional.