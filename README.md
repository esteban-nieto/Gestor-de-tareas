# Gestor de Tareas Académicas - Arquitectura Hexagonal

## Descripción del Problema
Esta aplicación permite gestionar tareas académicas de manera básica, cumpliendo con las siguientes funcionalidades mínimas:
- Registrar una tarea
- Listar tareas (pendientes y completadas)
- Marcar una tarea como completada
- Consultar tareas pendientes
- Eliminar una tarea

**Reglas de negocio básicas:**
1. Una tarea debe tener título
2. No se deben registrar tareas con título vacío
3. Una tarea completada debe cambiar su estado
4. Las tareas se identifican por un ID único
5. El listado debe distinguir tareas pendientes y completadas

## Estructura del Proyecto
El proyecto sigue la arquitectura hexagonal (puertos y adaptadores) con la siguiente organización:

```
src/main/java/com/tareas/
├── TareasApplication.java              # Punto de entrada de la aplicación
├── domain/                             # Lógica de negocio pura
│   ├── model/Tarea.java               # Entidad del dominio
│   ├── exception/ValidationException.java
│   └── service/TareaDomainService.java
├── application/                        # Casos de uso y puertos
│   ├── port/
│   │   ├── in/InputPort.java          # Puerto de entrada
│   │   └── out/Repository.java        # Puerto de salida
│   └── service/TaskApplicationService.java # Orquestador de la aplicación
├── usecase/                            # Lógica específica por caso de uso
│   ├── CrearTareaUseCase.java
│   └── ... (otros casos de uso)
└── adapter/                            # Adaptadores
    ├── in/web/TareaController.java    # Adaptador REST
    └── out/memory/InMemoryRepository.java  # Adaptador Memoria
```

## Pasos para Ejecutar

### Requisitos Previos
- Java JDK 17 o superior
- Maven 3.6 o superior
- Conexión a internet (para descargar dependencias)

### Instrucciones
1. Clonar el repositorio:
   ```bash
   git clone [URL_DEL_REPOSITORIO]
   cd tareas-app
   ```

2. Compilar el proyecto:
   ```bash
   mvn clean package
   ```

3. Ejecutar la aplicación:
   ```bash
   mvn spring-boot:run
   ```

4. Abrir en el navegador:
   - Frontend web: http://localhost:86/
   - API REST: http://localhost:86/api/tareas

### Uso de la Aplicación
- **Agregar tarea**: Escriba el título en el campo de texto y haga clic en "Agregar Tarea" o presione Enter
- **Completar tarea**: Haga clic en el botón "Completar" junto a una tarea pendiente
- **Eliminar tarea**: Haga clic en el botón "Eliminar" junto a cualquier tarea
- **Visualización**: Las tareas pendientes y completadas se muestran en listas separadas

## Tecnologías Utilizadas
- **Java 17**: Lenguaje de programación
- **Spring Boot 3.3.0**: Framework para crear aplicaciones Java
- **Maven**: Gestor de dependencias y construcción del proyecto
- **HTML5/CSS3/JavaScript Vanilla**: Para el frontend web simple
- **Embedded Tomcat**: Servidor web incluido en Spring Boot

## Explicación de Puertos y Adaptadores

### Puertos (Interfaces/Contratos)
Los puertos definen los contratos entre el núcleo de la aplicación y el mundo exterior, manteniendo la independencia tecnológica.

**Puerto de Entrada (`application.port.in.InputPort`):**
- Define los métodos que el exterior puede usar para interactuar con la aplicación
- Operaciones: crear tarea, listar tareas, completar tarea, consultar pendientes, eliminar tarea
- Implementado por: Casos de uso (`usecase/*.java`)

**Puerto de Salida (`application.port.out.Repository`):**
- Define cómo la aplicación persiste y recupera datos
- Operaciones: guardar, buscar por id, listar todos, listar pendientes, listar completadas, eliminar
- Implementado por: Adaptadores de salida (`adapter.out.*`)

### Adaptadores
Los adaptadores traducen entre los puertos y las tecnologías específicas de entrada/salida.

**Adaptador de Entrada (`adapter.in.web.TareaController`):**
- Tecnología: REST API con Spring MVC
- Traduce peticiones HTTP a llamadas al puerto de entrada
- Endpoints:
  - `POST /api/tareas` → crear tarea
  - `GET /api/tareas` → listar todas las tareas
  - `GET /api/tareas/pendientes` → listar pendientes
  - `PATCH /api/tareas/{id}/completar` → completar tarea
  - `DELETE /api/tareas/{id}` → eliminar tarea

**Adaptador de Salida (`adapter.out.memory.InMemoryRepository`):**
- Tecnología: Almacenamiento en memoria (HashMap)
- Implementa el puerto de salida usando estructuras de datos de Java
- Adecuado para demostración y testing (no persiste entre ejecuciones)

**Frontend Web (`static/index.html`):**
- Tecnología: HTML, CSS y JavaScript vanilla
- Comunica con la API REST mediante fetch API
- Interfaz sencilla para demostrar el funcionamiento completo

## Características de la Arquitectura Hexagonal
1. **Separación de Responsabilidades Claras:**
   - El dominio contiene solo lógica de negocio pura
   - Los casos de uso orquestan las operaciones
   - Los adaptadores manejan preocupaciones tecnológicas específicas

2. **Independencia de Framework:**
   - El dominio no conoce nada sobre Spring, HTTP o bases de datos
   - Los casos de uso solo dependen de los puertos, no de implementaciones

3. **Facilidad de Testing:**
   - Los casos de uso pueden probarse en unidad mockando los puertos
   - Los adaptadores pueden reemplazados por otros (ej: en memoria → base de datos real)

4. **Flexibilidad para Cambios Tecnológicos:**
   - Para cambiar a una base de datos real, solo se necesita implementar un nuevo adaptador de salida
   - Para cambiar de REST a GraphQL o gRPC, solo se necesita un nuevo adaptador de entrada
   - El núcleo de la aplicación permanece sin cambios

## Decisiones de Diseño Técnico
1. **Persistencia en Memoria:** Se eligió para simplificar la demostración y evitar dependencias externas de bases de datos. En un entorno productivo, se reemplazaría por un adaptador JPA u otro similar.

2. **REST como Adaptador de Entrada Principal:** Se seleccionó por su simplicidad y amplio soporte, aunque la arquitectura permite fácilmente adaptadores adicionales.

3. **Validación en el Dominio:** Las reglas de negocio (título no vacío) se implementan en el servicio de dominio para asegurar que se cumplan sin importar el punto de entrada.

4. **Respuesta HTTP Estándar:** Los endpoints siguen convenciones REST adecuadas con códigos de estado apropiados.