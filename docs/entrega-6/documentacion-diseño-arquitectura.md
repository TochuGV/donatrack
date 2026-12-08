# Documentación de Diseño y Arquitectura de Software

## Diagramas de Arquitectura

### Diagrama de Despliegue

<img width="2582" height="2101" alt="Diagrama de Despliegue y Componentes - Entrega 6 drawio" src="https://github.com/user-attachments/assets/430f61d7-cbb6-4616-990b-275355b956ae" />

---

### Bonus: Implementación de un SSO con soporte de Social-Login.

<img width="2582" height="2101" alt="Diagrama Bonus - Entrega 6 drawio" src="https://github.com/user-attachments/assets/3ded3a1c-2820-43db-acea-0a1c44804e58" />


---

## Pregunta de Discusión

### ¿Priorizar eficiencia y tipado fuerte con gRPC es más adecuado que la flexibilidad en consultas que ofrece GraphQL, o depende estrictamente del contexto del sistema?

Depende estrictamente del contexto arquitectónico y de quién sea el consumidor, ya que ambas alternativas no son mutuamente excluyentes y suelen complementarse dentro de un mismo sistema. Cuando se busca flexibilidad en las consultas hacia el cliente y evitar over-fetching o under-fetching, desacoplar la evolución del frontend y agregar múltiples fuentes en una sola petición, conviene utilizar GraphQL. En cambio, para la comunicación interna entre microservicios, donde se prioriza el tipado fuerte mediante contratos estrictos, muy baja latencia gracias a la serialización binaria, soporte para ecosistemas políglotas y streaming en tiempo real, gRPC resulta más adecuado.
