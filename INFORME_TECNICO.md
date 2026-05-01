# Informe Técnico: Gestor de Tareas Académicas con Arquitectura Hexagonal

## 1. Contextualización del Caso

El proyecto consiste en desarrollar una aplicación básica para la gestión de tareas académicas que permita a los usuarios registrar, consultar, completar y listar tareas pendientes. Este caso fue seleccionado porque presenta reglas de negocio simples pero suficientes para demostrar claramente los principios de la arquitectura hexagonal (también conocida como arquitectura de puertos y adaptadores).

El problema abordado es común en entornos académicos y profesionales: la necesidad de organizar y controlar actividades pendientes de forma estructurada. Aunque parezca trivial, implementar correctamente incluso un sistema simple requiere considerar aspectos como separación de responsabilidades, mantenibilidad y testabilidad - todos ellos centrales en la arquitectura hexagonal.

## 2. Justificación de la Arquitectura

La arquitectura hexagonal fue elegida por varias razones fundamentales:

### 2.1 Separación de Responsabilidades
Esta arquitectura obliga a separar claramente:
- **Dominio**: Contiene la lógica de negocio pura (entidades Tarea, reglas de validación)
- **Casos de uso**: Orquestan las operaciones del dominio
- **Puertos**: Definen contratos de entrada/salida sin detalles tecnológicos
- **Adaptadores**: Manejan tecnologías específicas (REST, bases de datos, etc.)

### 2.2 Independencia Tecnológica
El núcleo de la aplicación (dominio + casos de uso) no depende de:
- Frameworks web (Spring, Servlets, etc.)
- Bases de datos específicas
- Tecnologías de frontend
- Bibliotecas externas de persistencia

Esto se logra mediante la inversión de dependencias: tanto los adaptadores de entrada como de salida dependen del núcleo, nunca al revés.

### 2.3 Facilidad de Testing
Con esta arquitectura:
- Los casos de uso pueden probarse en unidad mediante mocks simples de los puertos
- No se necesitan contenedores web ni bases de datos reales para tests de lógica de negocio
- Los adaptadores pueden probarse aisladamente del núcleo

### 2.4 Evolutividad
Cambiar tecnologías se vuelve trivial:
- Para usar una base de datos real: solo crear un nuevo adaptador de salida que implemente `Repository`
- Para añadir una interfaz CLI: solo crear un nuevo adaptador de entrada que use `InputPort`
- Para cambiar de REST a GraphQL: solo reemplazar el adaptador de entrada web
El núcleo de la aplicación permanece completamente intacto.

## 3. Esquema Estructural

```
┌─────────────────────────────────────────────────────────────────────┐
│                            APLICACIÓN                             │
│                                                                     │
│  ┌─────────────────────┐    ┌─────────────────────────────────┐   │
│  │   DOMINIO PURO      │    │     CASOS DE USO                │   │
│  │  (model/Tarea.java) │    │  (usecase/*UseCase.java)        │   │
│  │  (service/...)      │    │  - CrearTareaUseCase            │   │
│  │  (exception/...)    │    │  - ListarTareasUseCase          │   │
│  │                     │    │  - CompletarTareaUseCase        │   │
│  └─────────────▲───────┘    │  - ConsultarPendientesUseCase   │   │
│                │            │  - EliminarTareaUseCase         │   │
│                │            └───────────────▲─────────────────┘   │
│                │                            │                     │
│  ┌─────────────┴───────┐    ┌───────────────┴─────────────────┐   │
│  │   PUERTOS (CONTRATOS)│    │   ADAPTADORES DE ENTRADA/SALIDA │   │
│  │  (application/port/)  │    │  (adapter/)                     │   │
│  │  ├─ in/InputPort.java │    │  ├─ in/web/TareaController.java │   │
│  │  └─ out/Repository.java│    │  └─ out/memory/InMemoryRepository.java │ │
│  └─────────────▲───────┘    └───────────────▲─────────────────┘   │
│                │                            │                     │
│  ┌─────────────┴───────┐    ┌───────────────┴─────────────────┐   │
│  │ IMPLEMENTACIÓN PUERTO│    │   TECNOLOGÍAS ESPECÍFICAS     │   │
│  │ (TaskApplicationService)│    │  (REST/HTTP, HTML/JS, HashMap)  │   │
│  └───────────────────────┘    └───────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

Flujo de datos típico:
1. El usuario interactúa con el frontend (index.html)
2. El frontend hace una petición HTTP al adaptador de entrada (TareaController)
3. El adaptador traduce la petición a una llamada al caso de uso correspondiente (puerto de entrada)
4. El caso de uso valida y ejecuta la lógica de negocio usando el dominio
5. Si se necesita persistencia, el caso de uso llama al puerto de salida (Repository)
6. El adaptador de salida (InMemoryRepository) traduce la llamada a la tecnología específica (HashMap en memoria)
7. El resultado sigue el camino inverso de vuelta al usuario

## 4. Explicación de Componentes

### 4.1 Dominio
- **Tarea.java**: Entidad que representa una tarea académica con atributos id, título, estado de completado y fecha de creación. No contiene lógica de negocio, solo representa el estado.
- **ValidationException.java**: Excepción específica para validaciones de dominio, permitiendo diferenciar errores de negocio de otros tipos de fallos.
- **TareaDomainService.java**: Contiene la lógica de negocio pura. En este caso, valida que una tarea tenga un título no vacío antes de ser procesada.

### 4.2 Puertos de Entrada/Salida
- **InputPort.java**: Define las operaciones que el exterior puede realizar sobre la aplicación (crear, listar, completar, consultar pendientes, eliminar). Es la API que el núcleo ofrece al mundo exterior.
- **Repository.java**: Define cómo la aplicación persiste y recupera datos. Abstrae los detalles de almacenamiento permitiendo cambiar de tecnología sin afectar el núcleo.

### 4.3 Casos de Uso
Cada caso de uso orquesta una operación específica del negocio:
- **CrearTareaUseCase**: Valida la tarea mediante el servicio de dominio y la persiste
- **ListarTareasUseCase**: Simplemente delega al repositorio para obtener todas las tareas
- **CompletarTareaUseCase**: Busca la tarea, marca como completada y la guarda
- **ConsultarPendientesUseCase**: Delegue al repositorio para obtener solo tareas pendientes
- **EliminarTareaUseCase**: Verifica existencia y elimina del repositorio

### 4.4 Adaptadores
- **TareaController.java**: Adaptador de entrada REST que traduce peticiones HTTP a llamadas al InputPort. Usa anotaciones de Spring MVC para mapear endpoints.
- **InMemoryRepository.java**: Adaptador de salida que implementa Repository usando un HashMap en memoria. Adecuado para demos y tests, pero fácilmente reemplazable por JPA, MongoDB, etc.

### 4.5 Frontend
El archivo `static/index.html` contiene una interfaz web simple que:
- Permite agregar nuevas tareas mediante un formulario
- Muestra listas separadas de tareas pendientes y completadas
- Permite marcar tareas como completadas o eliminarlas
- Comunica con la API REST mediante fetch API y actualiza la UI dinámicamente

## 5. Conclusiones

### 5.1 Logros Objetivos
La implementación cumple con todos los requisitos mínimos establecidos:
✅ Estructura de proyecto organizada por arquitectura hexagonal
✅ Dominio independiente de frameworks (sin importaciones de Spring en domain/)
✅ Casos de uso claramente diferenciados y enfocados en una sola responsabilidad
✅ Puertos de entrada y salida definidos mediante interfaces
✅ Adaptador de entrada funcional (REST controller)
✅ Adaptador de salida para persistencia básica (in-memory)
✅ Persistencia simple en memoria (HashMap)
✅ Evidencia de ejecución funcional (aplicación compilable y ejecutable)
✅ README con instrucciones de instalación y ejecución
✅ Explicación breve de la arquitectura utilizada

### 5.2 Beneficios Obtenidos
1. **Mantenibilidad**: Cambiar la tecnología de persistencia solo requiere modificar/añadir un adaptador de salida sin tocar el dominio ni los casos de uso.
2. **Testabilidad**: La lógica de negocio puede probarse aislada de tecnologías externas.
3. **Flexibilidad**: Soporta múltiples puntos de entrada (por ejemplo, se podría añadir un adaptador CLI sin cambiar ni una línea del dominio).
4. **Claridad**: La separación de preocupaciones hace que el código sea más fácil de entender y modificar.

### 5.3 Lecciones Aprendidas
1. La inversión de dependencias es clave: los detalles tecnológicos dependen del dominio, nunca al revés.
2. Definir bien los puertos (contratos) desde el inicio ahorra mucho trabajo futuro.
3. Incluso aplicaciones simples se benefician enormemente de una arquitectura limpia cuando se considera el mantenimiento a largo plazo.
4. La arquitectura hexagonal no agrega complejidad innecesaria para casos simples; por el contrario, simplifica la organización del código.

### 5.4 Posibles Mejoras
Para una versión productiva, se considerarían:
1. Reemplazar el adaptador de salida en memoria por uno basado en JPA/Hibernate o Spring Data
2. Añadir validaciones adicionales en el dominio (longitud máxima de título, etc.)
3. Implementar manejo de errores más sofisticado en los adaptadores
4. Añadir seguridad (autenticación/autorización) mediante adaptadores de entrada especializados
5. Incluir tests unitarios para casos de uso y tests de integración para adaptadores

## 6. Bibliografía Consultada
- Alistair Cockburn. "Hexagonal Architecture". 2005.
- Robert C. Martin. "Clean Architecture: A Craftsman's Guide to Software Structure and Design". 2017.
- Documentación oficial de Spring Boot: https://spring.io/projects/spring-boot
- Fowler, Martin. "Patterns of Enterprise Application Architecture". 2002.

---
*Informe técnico elaborado para la demostración de comprensión de arquitectura hexagonal mediante la implementación práctica de un gestor de tareas académicas.*