# Documentación de Diseño y Arquitectura de Software

## Diagramas de Arquitectura

### Diagrama de Despliegue

<img width="1385" height="1057" alt="DiagramaDeDespliegue (1)" src="https://github.com/user-attachments/assets/69440eac-48fe-46eb-ac0e-e827b8694395" />

---

## Modelado del Dominio

### Diagrama de Clases de Logistica

<img width="1967" height="2228" alt="image" src="https://github.com/user-attachments/assets/52346202-a1e8-43f1-ad2d-ff00096388d3" />

---

### Diagrama de Clases de Donaciones

<img width="3583" height="2129" alt="image" src="https://github.com/user-attachments/assets/af2cf7ce-6015-4503-ab86-15bdabfca486" />

---

## Justificaciones de diseño

---

## Servicio de Donaciones

### Volumen y Peso de un Bien  
Añadimos los atributos largo, ancho, alto y peso a la Clase bien, junto con la clase Medida la cual asocia un valor Double con una unidad de medida (metros, gramos, etc). Anteriormente, los bienes se cuantificaban según la cantidad del itemBien que lo contenía y la unidad de medida asociada a la subcategoría del Bien (por ejemplo, 5 litros del Bien leche) sin embargo, con esta implementación no podíamos guardar la dimensión o peso de bienes cuya subcategoría era UNIDADES. Ahora, el atributo de ItemBien de cantidad sirve para medir unidades de un Bien, el cual siempre tendrá un volumen y un peso asociado, la unidad asociada a su subcategoría solo servirá para ver si el peso del bien se representa en gramos o litros (haciendo conversión de 1 a 1). Permitiendo así poder guardar los datos necesarios para la integración con el servicio de logística.

### Coordenadas de una Entidad Beneficiaria y Cambios a la clase Dirección  
Dirección ahora tiene de atributo a la Clase Ubicación, la cual representa la altitud y longitud de una coordenada, datos que son necesarios para la integración con la API externa de generación de Rutas. Planteamos que la mejor alternativa para poder guardar esto es que a la hora de guardar en Repositorio una Entidad Beneficiaria, nos integramos con la API Nominatim, que al pasarle una Dirección (en este caso la que llega de la Request de Create) devuelve sus coordenadas, con las cuales instanciamos la Dirección de la Entidad Beneficiaria. De esta forma, Logística recibe las coordenadas sin tener que calcularlas, evitando posibles retrasos en el sistema al hacer múltiples llamadas sincrónicas por cada dirección que le llega.

---

## Servicio de Logistica

### GeneradorDeRutas
Al igual que las clases Importador y Matchmaker, tenemos esta clase con un único método ‘generarRutas()’ para proveer un Dominio enriquecido a nuestro sistema. El Generador es conocido por el service de Logística, el cual al tener que generar las rutas de forma diaria, llama a esta entidad de dominio pasándole por parámetro las entregas a realizar y los camiones, los cuales consulta de forma dinámica. Luego, el generador, para calcular las rutas tiene como atributo la interfaz GeneradorRutasApi la cual forma parte de un patrón adapter que nos permite integrarnos al componente de externo y utilizarlo de la forma más limpia y fácil de mantener posible.

### Integración con la API externa
La comunicación entre Logística y la API externa de generación de Rutas debe realizarse de forma asincrónica, mediante Webhook. Logística envía una petición de POST a la API externa mediante el método generarRutas, y luego, cuando esta operación termine, la API externa mandará una petición de POST a una URL de callback la cual debemos exponer mediante ngrok. De esta forma nuestro servicio de logística no se termina bloqueando cada que realiza una petición a la API externa. 
Al inicio de cada ejecución de nuestro servicio de logística, le manda una petición de PATCH a la API externa para actualizar la URL de callback la cual utiliza para devolver los resultados, ya que esta es expuesta mediante ngrok, y cada vez que se ejecute puede generar una URL diferente a la anterior, por lo que se debe notificar a la API externa. 
En caso de falla del webhook, ahí sí se deberá realizar de forma manual una petición de GET sincrónica a la API externa mediante Polling.

### Patrón Adapter para la integración con la API externa
Al estar integrándonos con una API externa, empleamos el patrón Adapter para así encapsular las llamadas y envíos de mensaje en métodos polimórficos que se cumplen mediante una interfaz, de esta forma, minimizamos el acoplamiento con los servicios externos con los que nos integramos, ya que permite que nuestra capa de service no tenga que conocer nada del componente externo, solo se hace el llamado al adapter, y sabe que se va a resolver. Si en el día de mañana queremos integrarnos con una API diferente por algún motivo, nuestro código existente se mantendrá intacto, solo tendríamos que agregar un Adapter nuevo que cumpla con el contrato establecido, cuyo connector si se acoplara al servicio externo (principio OPEN/CLOSED). Esto también facilita enormemente el mockeo de la integración con la API externa.

### Representación en el Back de la comunicación Webhook
Creamos un Controller y Service aparte para los metodos de comunicación con webhook con la API externa (registro de grupo y actualización de URL de callback), esto lo planteamos para poder minimizar las responsabilidades de adapter de generación de Rutas (Single Responsability) ya que no tiene porque saber estos metodos especificos de como funciona técnicamente el componente externo. Tampoco son representados en el dominio, ya que son medidas de implementación para el concepto de dominio de generar rutas, pero no representan parte del concepto de generar rutas en nuestro dominio.

### Ruta generada
La entidad Ruta nace al recibir una petición de post mediante nuestro endpoint de callback. Esta clase posee toda la información que nos devuelve el componente externo destacando la presencia de una lista de Paradas y un Camión asignado. Cada Ruta posee, además, un estado asociado: “PENDIENTE” (con el cual se instancia), “EN_PROCESO” y “FINALIZADA” (con máquina de estado implementada). Cuando un chofer indique el comienzo o finalización de una Ruta, manda la petición de patch indicada al service de logística, estas modificaciones de estado de ruta impactaran en los estados de sus Entregas asociadas y, por ende, de las donaciones que forman parte de estas entregas.

### Parada
Es información puntual sobre los distintos destinos que debe parar el camión, tiene un número que permite identificar el orden de paradas, la fecha esperada de llegada y una Entrega asociada que posee información sobre qué lleva el camión y hacia donde.

### Entrega
Es la clase que posee la información de lo que se está entregando en cada Parada que va a tener un camión durante su viaje, como la dirección de destino, las donaciones asociadas, y el peso y volumen total. A la hora de generar rutas, primero obtenemos aquellas entregas que por alguna razón no pudieron entregarse y volvieron a depósito o siquiera asignarse a un camión, luego conseguimos del service de donaciones las donaciones asignadas a entidades beneficiarias, y se agrupan aquellas que están asignadas a la misma dirección de destino, para así instanciar entregas, a partir de estas entregas y los camiones disponibles, es que se llama al Generador de Rutas. Es decir, una entrega es un conjunto de donaciones asociadas a una misma dirección, ya que si no realizaramos esta agrupación estaríamos teniendo muchas entregas distintas y, entonces, paradas diferentes pero con una misma dirección de destino, lo cual primero no tendría sentido y segundo podría generar resultados incorrectos a la hora de generar rutas.
Todas las entregas estarán en estado “PENDIENTE” (pendiente a ser asignada a una ruta) hasta que se ejecute la API externa. En ese caso, aquellas entregas que se asignaron a una ruta pasarán a “ASIGNADA”, y las que no fueron asignadas se mantendrán en “PENDIENTE”. Independientemente de esto, todas las entregas recibidas serán guardadas en memoria. Una vez que una entrega se asocie a la parada de una Ruta, cuando esta cambie su estado a “EN_PROCESO” cada entrega cambiará automáticamente su estado a “EN_TRASLADO”, luego el chofer debe notificar individualmente para cada entrega si efectivamente fue entregada o no, al finalizar la Ruta, si quedó alguna entrega cuyo estado se mantuvo “EN_TRASLADO” se asume que fracasó y se pasa al estado “NO_RECIBIDA”.

### Camiones
Poseen atributos que no cambian como patente, altura, etc. Y otros como Chofer y disponibilidad que pueden variar. Tenemos camiones ya instanciados en nuestro sistema, pero permitimos también el registro y modificación de estas entidades.
En cuanto a la disponibilidad de un camión, en el momento en el que es asignado a una Ruta el camión pasaría a estar no disponible. Luego, cuando la Ruta finaliza, vuelve a estar disponible.
Esta actualización se hace automáticamente, junto con todas las otras actualizaciones que ocurren en las entregas y donaciones asociadas a la Ruta.

### Chofer
Entidad simple que decidimos modelar para una mejor representación del dominio y trazabilidad de las entregas.

### Integración con donaciones
Diariamente, mediante Cron task, se ejecuta un proceso en el servicio de logística el cual mandará una petición de GET a un endpoint expuesto por el service de donaciones, el cual devuelve una lista de DTOs con la información relevante de todas las donaciones en estado “ASIGNACIÓN REALIZADA” (medidas de la donación, como peso y volumen, dirección e información de contacto de la entidad y el donante). En el servicio de rutas de logística se agruparan todas las donaciones por Dirección y se generarán las entregas que se enviaran al componente externo, junto con las que quedaron pendientes y los camiones que se encuentren disponibles, y ahí se mandará la petición a la API externa mediante el generador de rutas
Por parte de Donaciones, una vez que se envió una donación al service de Logística, esta donación cambia al estado “LISTA PARA ENTREGAR”. De no hacer esto, es decir, manteniendo el estado de  “ASIGNACIÓN REALIZADA” en el servicio de donaciones, al proximo dia que Logística pida donaciones, si la donación no fue asignada a ninguna ruta, se enviaría dicha donación por duplicado, ya que se habría mantenido en su estado original de “ASIGNACION_REALIZADA”. Por lo que se eligió transicionar a otro estado (“LISTA PARA ENTREGAR”) independientemente de lo que pase en el servicio de logística, hasta que le llegue una petición de dicho servicio para que el estado de la donación sea modificado. El cambio de Estado en una Entrega conlleva también un cambio de estado análogo a cada donación asociada a esta, por lo que se enviará una petición de patch de estado de donacion al servicio de donaciones desde el servicio de logística cada que una entrega cambie de estado, siguiendo el siguiente mapeo.

<img width="582" height="175" alt="image" src="https://github.com/user-attachments/assets/2bfbfdc8-0643-4ac1-a305-0c490fb38f54" />

### Integración de eventos
Anteriormente, teníamos una cola genérica para todas las notificaciones. Estas siempre cumplían el mismo contrato bajo el mismo DTO. Para la nueva entrega, no solo nos dimos cuenta de que los nuevos eventos tenían nuevos datos, sino que también debería haber una cola para cada tipo de evento. 

No estábamos aplicando correctamente el patrón Pub/Sub, ya que cada publicación de una notificación no iba hacia un tópico, sino a una única cola en particular. En cada Publisher había un método en particular que se llamaba y enviaba el mensaje a través del Broker, pero ahora, está hecho para que si se quisiera agregar un nuevo Listener pueda escuchar el mismo tópico sin tener que tocar el código en la clase Publisher.

Por cómo está hecho ahora, el mensaje está redactado dentro de NotificacionListener, antes se enviaba como parte del evento. Este cambio se debe a que los microservicios que publican solo deben emitir los datos importantes de los eventos, y no publicar nada sobre la forma en la que lo va a ver el usuario que vaya a consumir dicho evento, haciendo que el canal de origen quede limpio en relación al canal de comunicación.

### **Monitoreo de camiones en tiempo real**
Entre las dos alternativas, optamos por la segunda opción, la cual es la aplicación móvil utilizada por el conductor. El modelado del dominio y como seria su funcionamiento seria lo siguiente:

La forma de reportar la geolocalización va a ser mediante un Broker intermediario entre la aplicación móvil y nuestro sistema, logrando así una integración asincrónica que trae muchas ventajas. Esto consiste en que de forma periódica (un intervalo de tiempo predeterminado), la aplicación móvil que posee el chofer irá enviando reportes de la ubicación actual del camión a un tópico específico, el Broker lo recibe y se encarga de permitir que nuestro sistema, el cual se encuentra suscrito a dicho tópico, pueda ir consumiendo estos mensajes y actualizando la entidad Viaje asociada a esa ruta en proceso. Esto último lo va a ir gestionando la entidad Dashboard, que es la entidad encargada de recibir y procesar la actualización del camión. Los reportes enviados poseen, además de la ubicación exacta y fecha de registro, la patente del camión, lo cual nos permite encontrar el Viaje específico para poder actualizarlo.  
Como principal beneficio de esta integración asincrónica, que no tendríamos con una sincrónica mediante HTTP, es que si se cae nuestro sistema o hay picos de tráfico, no hay problema, ya que los mensajes van a estar guardados de forma segura en el Broker. Nuestro sistema podrá ir consumiendo y registrando las ubicaciones a su propio ritmo una vez restablecido, desacoplando la disponibilidad de la aplicación móvil de la de nuestro servidor.
#### Clase Viaje
- La clase Ruta, por más de que sea dinámica en el sentido de que van a ir variando sus atributos una vez instanciada, tiene algunos detalles interesantes que a la hora de realizar un seguimiento en tiempo real no está contemplado. Nunca se tiene la ubicación actual del camión que está realizando dicha ruta, ni tampoco se sabe en qué momento se realizó la actualización de dicha ubicación. De esta forma, creamos la entidad **Viaje** que posee estos 2 atributos (*ubicacionActual* y *fechaUltimaActualizacion*) que resuelven estos dos problemas de trazabilidad de la ruta y, a su vez, la ruta asociada.
- En cuanto a los métodos, el más interesante es el que se encarga de actualizar la ubicación, al cual accede el Dashboard cada vez que consume un evento/mensaje del Broker enviado por la aplicación móvil encargada de localizar el camión. Hay otros dos que sirven para calcular el porcentaje de avance en relación a las paradas de la ruta y la obtención del camión asociado a la ruta, la cual va a servir para la otra clase.
#### Clase Dashboard
- Esta clase no posee atributos, pero contiene dos métodos. Uno el cual se encarga de registrar el inicio del viaje y otro para actualizar la ubicación del viaje, cuyos parámetros son la patente del camión, la fecha de registro y la nueva ubicación, que los recibe del componente externo encargado de la localización del camión (aplicación móvil). El inicio de viaje (y la instanciación de la clase Viaje) se da en el momento de que una Ruta pasa de estado “PENDIENTE” a “EN_PROCESO”. Luego, cuando una ruta finaliza, la entidad viaje deja de tener sentido y es eliminada de su repositorio designado.  
- Esta clase está orientada a un servicio de dominio, quien va a tener un repositorio de viajes inyectado. Este repositorio va a guardar los viajes activos en el momento, los cuales van a estar identificados bajo el ID de la ruta, para no agregar información adicional innecesaria y porque un Viaje no tiene “vida” de forma independiente a su ruta, por ende, es correcto que sea identificado con el ID de la misma. Además es una forma de saber cuáles son las rutas que se encuentran en proceso, más allá de lo que pueda indicar esta clase.
- Cabe destacar además que al ser entidades cuyo tiempo de vida depende de la duración de su ruta específica, una vez que esta ruta finaliza, no tenemos razón de seguir persistiendo al viaje, por lo que una vez que ocurre esto, se hace un DELETE de su viaje asociado.

---

## Pregunta de Discusión

### ¿La precisión y confiabilidad de dispositivos GPS dedicados justifican su costo frente a la flexibilidad y menor inversión de una app móvil para el seguimiento de camiones?

Se opta por la alternativa de aplicación móvil utilizada por el chofer como mecanismo de seguimiento de las rutas de los camiones. La decisión se fundamenta en criterios de costo de adopción, velocidad de implementación y adecuación al contexto de una organización sin fines de lucro, donde la necesidad principal en esta etapa es obtener visibilidad operativa básica de las entregas activas y no telemetría de alta precisión. En una ONG, la pregunta correcta no es “¿qué tecnología es objetivamente superior?”, sino “¿qué tecnología tiene menor costo de entrada y maximiza el valor operativo obtenido?”.  

Si se tratara de una empresa completamente orientada a la logística y con fines de lucro el criterio de decisión sería diferente, y si se valoraría más que la tecnología sea superior y más precisa. Pero en el caso de nuestra organización, que es sin fines de lucro el criterio apunta más a maximizar los resultados quizá sacrificando un poco de precisión y gastando lo menos posible, ya que un dispositivo GPS tiene un gasto mensual constante.  

También, lo más probable es que la flota de camiones que tenemos sea tercerizada (suele ser el caso para ONGs), en ese caso directamente no sería posible la instalación de dispositivos GPS, ya que esto implica realizar modificaciones al camión, por lo que esto se debería consultar y confirmar.  

En el caso de nuestro dominio de DonaTrack, no necesitamos un historial de la ubicación exacta de todas las rutas que estuvieron en proceso. La entidad Viaje solo va a existir cuando el camión esté realizando el camino de la ruta. Por lo tanto, con la aplicación móvil es suficiente para enviar la ubicación, tal vez sin la misma precisión que puede otorgar un dispositivo GPS, pero siendo funcional y adecuada para lo que se quiere mostrar en el panel.  

Si bien los dispositivos GPS dedicados ofrecen mayor confiabilidad, precisión y estabilidad respecto del teléfono del conductor y mejor trazabilidad, su adopción implica inversión en hardware, instalación y costos mensuales por vehículo. En cambio, la aplicación móvil permite reutilizar un dispositivo ya disponible (el del chofer), reducir el costo inicial y desplegar la solución de forma más rápida y menos compleja, lo que resulta más compatible con un escenario de Mínimo Producto Viable.  

Se deja prevista como evolución futura la sustitución del origen de geolocalización por dispositivos GPS dedicados si la organización es dueña de la flota de camiones, necesita mayor auditabilidad o requiere un nivel de precisión y confiabilidad superior.  

No obstante, desde nuestro rol de sistemas, es necesario efectuar las siguientes preguntas al cliente dada la desinformación actual respecto a este tópico:
- **¿Cuál es el presupuesto disponible para la implementación del servicio de logística?**  
- **¿Los camiones son tercerizados o son propios de DonaTrack?, ya que esto impacta en la predisposición a colocar un dispositivo IoT (GPS).**  
- **¿Qué tan elevada es la necesidad de precisión en el sistema a la hora de seguir las rutas?**  
- **¿Nos interesa persistir el recorrido de un camión a lo largo de un viaje para una ruta dada?**  
- **¿Hay requisitos funcionales no mencionados o futuros que podrían llegar a afectar a este servicio?**  
