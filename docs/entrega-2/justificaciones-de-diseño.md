# Justificaciones de Diseño

### Necesidades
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
