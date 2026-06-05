# Diagrama de clases

## Diagrama de Clases de Donaciones
<img width="2792" height="1737" alt="diagrama-clases-donaciones" src="https://github.com/user-attachments/assets/d501d4d7-1921-4cba-8d54-1bd31ae818cf" />

---

## Diagrama de Clases de Notificaciones
<img width="3026" height="727" alt="diagrama-clases-notificaciones" src="https://github.com/user-attachments/assets/ab59aff6-8ca7-483e-b419-6a59f94ba5a4" />

---

## Diagrama de Clases de Incentivos
<img width="2325" height="1115" alt="diagrama-clases-incentivos" src="https://github.com/user-attachments/assets/2a432614-c0f8-4c5a-b1f6-1fb33ce36368" />

---

# Diagrama de Despliegue
<img width="1754" height="1932" alt="Driagrama de despliegue  drawio" src="https://github.com/user-attachments/assets/e75ff31b-08ab-440b-befc-3e1337d2cee3" />

---

# Justificaciones de Diseño

## Necesidades
Para que el administrador pueda asignar donaciones eficientemente a través de los rankings diarios, el servicio de Asignación tiene que filtrar por necesidades "activas". En base a este planteo, diseñamos el ciclo de vida priorizando la inmutabilidad y la trazabilidad.
  
  - Manejo del Estado: La lógica de filtrado para los rankings en el AsignacionService depende directamente de la necesidad:
    - Necesidades Extraordinarias: Se consideran "inactivas" únicamente cuando su cantidad objetivo es alcanzada (están satisfechas).
    - Necesidades Recurrentes: Se consideran "inactivas" tanto si se satisface su objetivo de donaciones como si vence el límite de su periodo, lo que ocurra primero.
  
  - Trazabilidad e Inmutabilidad: Para garantizar la trazabilidad en el tiempo, el sistema no sobrescribe ni recicla registros. Cuando el periodo de una necesidad recurrente vence, la original queda                                     persistida de forma inmutable como registro histórico para futuras auditorías (exceptuando cuando se borra la entidad beneficiaria asociada). Para dar continuidad, el                                   sistema instancia una nueva necesidad para el ciclo siguiente, copiando los datos base y actualizando su fecha de inicio.
  - Persistencia: Aprovechamos el atributo fechaFinal para unificar el modelo de datos. En las recurrentes, marca el fin del periodo; en las extraordinarias, se setea en el momento exacto en que                         alcanzan su objetivo. Esto estandariza y optimiza las consultas en el repositorio al buscar necesidades finalizadas.
  - Procesamiento Asíncrono (Scheduler): Para no sobrecargar el flujo principal con cálculos en tiempo real, delegamos la renovación a una CronTask que se ejecuta diariamente a la 01:00 AM. Evalúa las                                          necesidades recurrentes vencidas el día anterior, cierra las expiradas y clona las nuevas. De esta forma, el servicio de asignación solo consulta un listado                                             pre-calculado de necesidades "activas".

  - Principio de Responsabilidad Única (SRP) y Alta Cohesión: El diseño separa estrictamente las responsabilidades lógicas y temporales:
      - La Necesidad: Su única responsabilidad es gestionar su estado y reglas de negocio (saber si está “activa”, satisfecha o vencida).
      - CronTask: Su única responsabilidad es el control temporal y la automatización del ciclo de vida de la necesidad.
      - AsignacionService: Se libera de realizar cálculos de fechas, dedicándose exclusivamente a orquestar los rankings y realizar las asignaciones.
  - Principio de Abierto/Cerrado (OCP): Unificar el estado mediante el atributo fechaFinal y delegar en la entidad la respuesta. Para el cálculo de fechas, implementamos un ENUM Periodo que encapsula                                          la lógica. Si en el futuro se requieren nuevos tipos de periodos, el sistema está abierto a su extensión agregando la lógica al ENUM, pero cerrado a                                                      modificaciones en los servicios principales.
  - Mantenibilidad y Robustez: La política de no reciclar registros y preservar el histórico aumenta la robustez. Protege la base de datos contra inconsistencias temporales y garantiza una                                            mantenibilidad a largo plazo, permitiendo auditorías exactas de cualquier periodo sin riesgo de que los datos hayan sido modificados.

---

## Incentivos

### El donante conoce su tipo de donante: ReferenciaExterna (TipoDonante)
- Las personas humanas y personas jurídicas son entidades separadas en Donaciones. Esto hizo que en la clase Donante tengamos que referenciar de alguna forma qué tipo de donante es, ya que puede ocurrir que una persona humana y una persona jurídica tengan el mismo ID y desde este servicio no se pueda identificar cuál es cuál. Estamos suponiendo que no vamos a utilizar UUID. 
- Teníamos dos alternativas ante este problema.
  - Creación de clase abstracta Donante en el microservicio de Donaciones
  - Creación de ReferenciaExterna en el microservicio de Incentivos, que es la alternativa que decidimos implementar.
### ReglaFactory: Clase encargada de instanciar cada regla
- Cada tipo de misión tiene un comportamiento distinto, a lo que denominamos regla (clase que contiene la logica de negocio de una mision), pero todos deberían seguir el mismo propósito, el cual es procesar una donación. Por lo tanto, decidimos crear una clase ReglaFactory, la cual tiene un único método ‘crear()’ que se va a encargar de instanciar la regla correspondiente en base al tipo que se requiera. Esto hace que se encapsule en un único punto la creación de estas instancias y también nos otorga extensibilidad, ya que nos permite crear futuras reglas sin pisar el código anterior.
### Cada categoría conoce a su siguiente categoría
- Como se mencionó en una consulta pasada, teníamos implementada una clase Mapa, la cual iba a contener un listado de categorías asociado, sacándole la responsabilidad a la clase Categoria de saber cuál era su siguiente categoría. Al ser una entidad únicamente de persistencia y de nulo comportamiento, se removió.
- Para reemplazarla se decidio optar por una clase Categoria responsable de saber que categoria le sigue, que misiones posee y en que orden, siendo esto ultimo lo que define a una categoria como tal y que termina determinando cuando se va a pasar de categoria (que seria cuando se complete la ultima mision de la lista).
- ¿Por que esta logica de "conocer a su siguiente" no se aplico en Mision?
  - La responsabilidad de establecer el orden de misiones es algo propio de la categoria, dicho orden varia de una categoria a otra y las misiones no tenian porque saber sobre esto. De esta forma la Mision enfoca su responsabilidad en lo que es logica de negocio de como completarla y, en general, su objetivo. Luego todo lo que es avanzar a traves de las mismas es "orquestado" por la categoria que las contiene.
  - Ademas, avanzar entre misiones esta estrechamente ligado con avanzar entre categorias, ya que al cumplir la ultima mision de la lista se avanza de categoria, esto nos dio una implementacion muy simple y comoda de manejar el avance y progreso del donante a traves de estas entidades.
### Mision
- Se trata de una entidad estatica que representa toda la informacion relevante de una mision, siendo esto su tipo, cantidad objetivo, insignia asociada y regla (logica de como se completa). Esta entidad no esta ligada a ningun donante y sus atributos no deben ser modificados de forma dinamica, para esto surgen las clases de Progreso y MisionCompletada...
### Un donante no debe modificar la misión: Clase Progreso y MisionCompletada
- La misión no debería ser algo que se pueda modificar, debe ser una entidad que quede fija una vez que se instancia, es por esto ultimo que ocurren dos cosas:
  - El donante tiene e interactua solo con la clase Progreso, que mediante el uso de la Regla de la mision asociada que posee puede procesar donaciones y brindar informacion de avance al donante, esta informacion se obtiene al comparar la cantidad actual de unidades de lo que se busque completar (atributo cantidadActuald dentro de Progreso) con la cantidad objetivo que esta dentro de la mision asociada.
  - La clase MisionCompletada nace para que el donante tenga un registro de cuándo completó su misión. El donante tiene una lista de misiones completadas, clase intermedia entre Donante y Mision, la cual ademas de la Mision como entidad estatica posee un atributo de fecha de cuando se completo, informacion que no es util persisitir. Todo esto se debe a que, como se menciono, la misión no debería ser algo que se pueda editar, y si se agrega un campo ‘fecha’ únicamente para esto, se estaría editando.
### Reglas
- Se tratan de las clases que contienen toda la logica de negocio de como se completa un tipo de mision. El donante al registrar una donacion, interactua con el Progreso, y este procesa dicha donacion con la regla de su mision asociada, esto se hace enviando la donacion y la cantidad de progreso actual. Con esta informacion, la regla, es capaz de trabajar la donacion y devolverle el nuevo valor actual de progreso.
### Completar y avanzar entre misiones y categorias
- Siguiendo con lo que estaba explicando de las reglas, cuando se obtiene el nuevo valor de progreso actual luego de procesar una donacion, se verifica si esta cantidad supera la establecida como objetivo por la mision asociada, si es asi entonces significa que hay que avanzar a la siguiente mision, interactucando con la categoria actual.
- ¿Que pasa si es la ultima mision? Aca, como se menciono previamente, es la propia categoria la encargada de darse cuenta de esto e interactuar con el donante para actualizarse a la siguiente categoria.

---

## Notificaciones
### Clase Notifiacion
- Es la entidad que nos permite persistir y manejar toda la informacion que se trabaja al enviar una notificacion a alguien. Contiene el Destinatario (con toda la informacion que este posee), fecha de creacion, el mensaje y un historial de estados por los que paso, teniendo 3 posibles estados: pendiente, completada y fallida.
- En este historial, ademas de guardar por cuales estados fue transcurriendo la notificacion, tambien se registra cuando inicio y cuando termino cada estado, y si se trata de un estado fallido se indica tambien el motivo.
### Clase Destinatario
- Es la forma que tenemos de encapsular toda la informacion relevante del individio al que queremos notificar de algo, esta clase contiene: alias (nombre) y medio de contacto, que este ultimo incluye su tipo y valor claramente.
- Es a traves del tipo de medio de contacto que elegimos el canal de notificacion, basicamente, el medio por donde nos queremos contactar.
### Cada canal como atributo: Clase Notificador
- Para facilitar la obtención del canal para enviar la notificación, pensamos que era una buena idea colocar cada canal como atributo de la clase. Estos siguen la interfaz CanalNotificacion y su valor depende del archivo de configuración del microservicio. Se creó una clase NotificacionesConfig, en donde se lee ese valor escrito y en base a eso, se instancia la clase correspondiente. Por ejemplo, se escribe ‘notificaciones.proveedor.whatsapp=real’. Esto significa que se va a instanciar la clase que tiene la implementación real para enviar mensajes por WhatsApp, si se hubiese puesto el valor ‘mock’, hubiese sido únicamente de prueba.
- Esto nos garantiza que la clase Notificador no sepa cuál es la implementación que se va a utilizar, lo que se traduce en desacoplamiento.
### ResultadoEnvio: Value Object (Patrón Result)
- En el pasado, los métodos ‘contactar()’ de la interfaz CanalNotificacion retornaban el motivo en formato ‘String’. La forma de comprobar si fue exitosa la operación, era basándose si el motivo era un campo ‘null’ o contenía texto. El problema de hacerlo de esta forma, más allá de la validación del atributo, va por un tema de mantenibilidad y extensibilidad. ¿Qué pasaría si quisiéramos agregar atributos nuevos para las respuestas en un futuro? Por ese motivo, nos pareció una mejor idea encapsular la respuesta que pueda venir de esa interfaz para utilizarla en la clase Notificador y que sea más sencillo de realizar el envío de notificaciones.
- Los atributos son los siguientes:
  - exitoso: boolean
  - motivoFalla: String
- Dentro de este VO, se crearon dos métodos: ‘exito()’ y ‘falla()’. Si cada vez que se tenía que utilizar este VO, se tenía que crear una nueva instancia, lo mejor era crear métodos estáticos los cuales contengan la respuesta predefinida sin la necesidad de tener que instanciar la clase cada vez que la quiera utilizar, dándonos como ventaja un único punto en el cual salen las respuestas.
  - El método ‘exito()’ retorna la creación de una instancia de esta clase haciendo que sea exitoso y que no haya un motivo.
  - El método ‘falla()’ retorna lo mismo, pero haciendo que no sea exitoso y con su propio motivo de falla.
### enviarNotificaciones(destinatarios, mensaje): Método de la clase Notificador
- Se decidió implementar este método, en una consulta que hicimos hace un tiempo nos hicieron la pregunta de cómo podríamos enviar más de una notificación para muchos destinatarios. No es algo que hayamos usado en la integración con los demás microservicios, pero para tenerlo como un método propio para utilizar dentro de Notificaciones, no estaba mal tenerlo a fines de Testing. Su funcionalidad consiste en repetir las veces necesarias el método ‘enviarNotificaciones()’ que contiene un único destinatario.
### ¿Qué pasaría si hay que cambiar la implementación real por otra?
- En este momento, con crear una clase nueva que implemente la interfaz CanalNotificacion y se desarrolle la implementación para ese medio de contacto, alcanza.

---

## Donaciones:
### Trazabilidad: 
- Nuestra entidad de dominio DonacionSegmentada posee una lista de RegistroEstadoDonacion, la cual sirve para mantener registro del historial de las donaciones,la cual es una clase que posee el estado de donación (EN_DEPOSITO, ASIGNADA, etc), la fecha en la que dicho estado fue asignado, y la fecha en que dicho estado término, además de una razón de adoptar dichos estados en caso de que la entrega haya fallado. Para consultar el estado actual de una donación, se consulta el último elemento de su lista de Registro de Estados. El primer registro se crea apenas la donación se segmenta, en el estado llamado EN DEPÓSITO. Se creó una máquina de estados para permitir únicamente transiciones válidas entre estados.
-En los casos donde se quiera cambiar de estado dicha Donación, se llama al método cambiarEstado, el cual setea la fecha de fin de Estado del estado anterior y agrega un nuevo RegistroEstadoDonacion a partir del nuevo estado pasado, el cual pasa a ser el estado actual.
La trazabilidad se consulta junto con la donación, al hacer una petición de GET de una donación en particular.

## Asignaciones y Algoritmos:
### Scheduler :
- La Clase AsignacionesScheduler que es la encargada de realizar el llamado al service de Asignaciones para que ejecute sus algoritmos todos los días a las 3 AM (momentos de poca carga en el sistema), los rankings son guardados en repositorio para que puedan ser consultados por los administradores a la mañana siguiente. También son eliminados los del día anterior.
  
## En cuanto a la representación de los algoritmos :
- Decidimos utilizar entidades de dominio que contengan la lógica de negocio para cada algoritmo individual (compatibilidad semántica, prioridad a sub atendidos) e implementen la interfaz Algoritmo.  Estos algoritmos son inyectados al service de asignación y llamados polimórficamente con el método buscarCandidatos. 
- Antes de generar los rankings, el service obtiene dinamicamente a traves de los repositorios todas las métricas que llegara a necesitar algún algoritmo en específico para poder funcionar (por ejemplo las donaciones recibidas por cada entidad beneficiaria el último trimestre).
- Luego, por cada donación cuyo estado sea "EN_DEPOSITO", el service ejecuta todos los algoritmos mediante la llamada polimórfica buscarCandidatos, pasandole a cada algoritmo la donación a evaluar, la lista de necesidades sin satisfacer con misma subcategoría que la donación, y las métricas en caso que los necesite, esto nos va a dejar con una lista de rankings por cada algoritmo.
-  Luego se verifica cuales son las necesidades que aparecen en todos los rankings, y crea un listado de todas las necesidades que aparecieron en todos los rankings, promediando sus puntajes a lo largo de todos los rankings. Caso contrario, muestra los rankings generados por todos los algoritmos de forma separada.
## Momento de Obtención de Métricas De Asignación:
- Al estar realizando la obtención de métricas de asignación desde el service de Asignaciones antes de pasarlas a cada algoritmo, se podría generar el riesgo de que haya problemas de sincronización de datos si, por ejemplo, en ese intervalo al ejecutar un algoritmo se asigna una donación a un ente (o algún otro suceso que pueda modificar las métricas), pero planteamos que ese riesgo se podría minimizar al estar corriendo las asignaciones a altas horas de la tarde, fuera de horario laboral, por lo que sería irrisorio pensar que podría suceder esto. Además, los administradores deberían saber que se corren los algoritmos a esta hora. De esta forma, ganamos eficiencia en nuestras entidades de Algoritmo, además de estar minimizando las responsabilidades delegadas a ellas

## Pregunta de Discusión : Implementación de Tarea Asincrónica de posibles asignaciones frente a generación de posibles asignaciones sincronica:
### En Tiempo Real:
- Si el enfoque es en tiempo real, los cambios se realizan de inmediato. A nivel de experiencia de usuario es ideal. 
- Como desventaja, si hay muchas donaciones para procesar en poco tiempo, puede colapsar el sistema tratando de generar posibles candidatos para las donaciones, introduciendo claros problemas de escalabilidad en nuestro proyecto, además de riesgos de desactualización de información relacionada a las métricas, ya que los algoritmos podrían correrse en horario pico, aumentando el riesgo de que las métricas a utilizar cambien momentos después de obtenerlas. 
- Debemos pensar también que al hacerlo en horarios de alta frecuencia de usuarios y donaciones, podría suceder que se esté modificando información en nuestra base de datos, accediendo en forma de escritura, mientras los algoritmos necesitan hacerlo por medio de la lectura. Esta espera por bloqueos (locks) entre pedidos al sistema podría generar también esperas mayores a las deseadas, empeorando la UX (user experience).
### De Forma Asincrónica:
- Para esas donaciones se pueden visualizar sus posibles candidatos utilizando tareas programadas en segundo plano fuera de horarios pico, se corren algoritmos de manera controlada para asignar los posibles candidatos de las donaciones disponibles, minimizando la carga de nuestro sistema y la posibilidad de obtener métricas desactualizadas. 
- La complejidad viene a raíz de la programación de estas tareas, ya sea por el control o por los posibles fallos, además de que la generación de rankings no se genera por demanda, sino que hay que esperar a que corran la tarea asincrónica necesaria.

---

# Video explicativo de flujos de n8n

https://drive.google.com/file/d/19osDP4mGGIkkJPW50Q90f8gdXLoqQeK2/view?usp=sharing 

# Video explicativo del flujo de notificaciones

https://drive.google.com/file/d/1tVSnsd3GJ5FBLoI6iZHZ6fgvP0X9wjJx/view?usp=sharing

# Video explicativo de la trazabilidad de los estados de una donación

https://www.youtube.com/watch?v=0wStxiQJNnYhttps://www.youtube.com/watch?v=0wStxiQJNnY