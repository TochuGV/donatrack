# Documentación de Diseño y Arquitectura de Software

## Diagramas de Arquitectura

### Diagrama de Despliegue

---

## Modelado de Datos

### Diagrama de Entidad-Relación de Donaciones

[diagrama-entidad-relacion-donaciones.puml](diagramas/diagrama-entidad-relacion-donaciones.puml)

---

### Diagrama de Entidad-Relación de Notificaciones

[diagrama-entidad-relacion-notificaciones.puml](diagramas/diagrama-entidad-relacion-notificaciones.puml)

---

### Diagrama de Entidad-Relación de Incentivos

[diagrama-entidad-relacion-incentivos.puml](diagramas/diagrama-entidad-relacion-incentivos.puml)

---

## Modelado del Dominio

### Diagrama de Clases de Donaciones

[diagrama-clases-donaciones.puml](diagramas/diagrama-clases-donaciones.puml)

---

### Diagrama de Clases de Incentivos

[diagrama-clases-incentivos.puml](diagramas/diagrama-clases-incentivos.puml)

---

### Diagrama de Clases de Logistica

[diagrama-clases-logistica.puml](diagramas/diagrama-clases-logistica.puml)

---

## Justificaciones de diseño

---

### Servicio de Donaciones

---

#### Subtítulo

---

## Servicio de Notificaciones

### Subtítulo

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