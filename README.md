
# Sistema de Gestión de Gimnasio

## Proyecto Final - Programación IV

Entrega #2 - Avance II

## Integrantes

- Ricardo Ramírez Luna
- Shirley Peraza

## Descripción

Este proyecto consiste en un sistema de gestión de gimnasio desarrollado
en Java con Spring Boot, que permite administrar usuarios, entrenadores,
clientes, clases, pagos de membresías y reservas.

El sistema cuenta con autenticación, control de acceso según el rol
del usuario, validaciones de negocio y almacenamiento persistente
de la información.

## Tecnologías utilizadas

- Java.
- Spring Boot.
- Spring Security.
- Spring Data JPA.
- Hibernate.
- Thymeleaf.
- HTML y CSS.
- Base de datos H2.
- Maven.
- Git y GitHub.

## Funcionalidades del sistema

### Módulo 1. Gestión de usuarios

- Registro de clientes y entrenadores.
- Consulta y edición de usuarios.
- Búsqueda por nombre o nombre de usuario.
- Validación de datos personales.
- Validación de correos electrónicos únicos.
- Gestión del estado activo e inactivo.
- Consulta y edición del perfil personal.

### Módulo 2. Seguridad y autenticación

- Inicio y cierre de sesión.
- Recuperación y restablecimiento de contraseña.
- Contraseñas protegidas mediante BCrypt.
- Control de acceso según los roles ADMIN, ENTRENADOR y CLIENTE.
- Restricción de inicio de sesión para usuarios inactivos.

### Módulo 3. Gestión de clases

- Registro y edición de clases.
- Asignación de entrenadores.
- Configuración de fechas y horarios.
- Configuración de la capacidad máxima.
- Validación de conflictos de horarios.
- Consulta de clases asignadas al entrenador.
- Consulta de cupos ocupados y disponibles.
- Cancelación de clases.

### Módulo 4. Gestión de pagos y morosidad

- Registro de pagos de membresías.
- Validación del monto del pago.
- Validación de fechas de pago y vencimiento.
- Validación del estado activo del cliente.
- Cálculo automático del estado de morosidad.
- Consulta del historial de pagos.
- Consulta del listado de clientes morosos.
- Consulta del estado de pago desde el perfil del cliente.

### Módulo 5. Gestión de reservas

- Consulta de clases disponibles.
- Registro de reservas.
- Validación de las reglas de negocio R1-R9.
- Consulta de reservas activas e históricas.
- Cancelación de reservas por parte del cliente.
- Cancelación administrativa de reservas.
- Cancelación automática de reservas cuando se cancela una clase.
- Monitoreo de reservas con filtros por clase y estado.

## Reglas de negocio

| Regla | Descripción |
|-------|-------------|
| R1 | Solo los clientes al día con sus pagos pueden reservar clases. |
| R2 | La clase debe contar con cupos disponibles. |
| R3 | No se pueden reservar clases canceladas o finalizadas. |
| R4 | No se permiten reservas con horarios traslapados. |
| R5 | No se permiten reservas activas duplicadas. |
| R6 | Las reservas tienen estado ACTIVA o CANCELADA. |
| R7 | El cliente puede cancelar hasta 15 minutos después del inicio de la clase. |
| R8 | El administrador puede cancelar reservas sin la restricción de los 15 minutos. |
| R9 | Al cancelar una clase, todas sus reservas activas pasan a CANCELADA. |

Las reglas de negocio se implementan en la capa de servicios.
Las operaciones de registro y cancelación de reservas utilizan
@Transactional para mantener la consistencia de los datos.

## Arquitectura del proyecto

El proyecto se encuentra organizado en las siguientes capas:

- model: entidades y enumeraciones del sistema.
- repository: acceso y consultas a la base de datos.
- service: lógica de negocio y validaciones.
- controller: procesamiento de solicitudes y respuestas.
- security: configuración de autenticación y autorización.
- templates: interfaces desarrolladas con HTML y Thymeleaf.

## Cómo ejecutar el proyecto

1. Abrir el proyecto en Visual Studio Code.
2. Abrir una terminal en la carpeta principal del proyecto.
3. Ejecutar el siguiente comando:

   ```bash
   ./mvnw spring-boot:run
   ```

4. Abrir en el navegador:

   http://localhost:8080/login

## Usuarios de prueba

| Rol | Usuario | Contraseña |
|-----|---------|------------|
| Administrador | admin | admin123 |
| Cliente | maria | maria123 |
| Entrenador | carlosp | carlosp123 |

Estas credenciales se utilizan únicamente para pruebas y
demostraciones académicas.

## Permisos según el rol

### Administrador

- Gestionar usuarios y entrenadores.
- Gestionar clases.
- Registrar pagos.
- Consultar clientes morosos.
- Consultar historiales de pagos.
- Monitorear y filtrar reservas.
- Cancelar reservas de los clientes.

### Entrenador

- Consultar y editar su perfil.
- Consultar las clases que tiene asignadas.
- Cancelar sus clases asignadas.
- Consultar y filtrar las reservas.

### Cliente

- Consultar y editar su perfil.
- Consultar clases y cupos disponibles.
- Reservar clases si se encuentra al día.
- Consultar sus reservas.
- Cancelar sus propias reservas según el tiempo permitido.
- Consultar su estado e historial de pagos.

## Base de datos

El sistema utiliza una base de datos H2 persistente.

Configuración de conexión:

- JDBC URL: jdbc:h2:file:./data/usuariosdb
- Usuario: sa
- Contraseña: vacía.

La consola H2 se encuentra disponible en:

http://localhost:8080/h2-console

El acceso a la consola está restringido al administrador.

La información se conserva al detener y reiniciar la aplicación.

Las principales tablas del sistema son:

- USUARIOS
- CLASES
- PAGOS
- RESERVAS

Las relaciones principales son:

- Un cliente puede tener varios pagos.
- Un cliente puede tener varias reservas.
- Una clase puede tener varias reservas.

La carpeta data se excluye del repositorio mediante .gitignore
para evitar publicar archivos locales de la base de datos.

## Casos de prueba de la Entrega #2

| Caso | Acción | Resultado esperado |
|------|--------|--------------------|
| C1 | Cliente moroso intenta reservar. | Reserva rechazada por morosidad. |
| C2 | Se registra un pago vigente y el cliente intenta reservar. | Reserva aceptada si cumple las demás reglas. |
| C3 | Cliente intenta reservar una clase llena. | Reserva rechazada por falta de cupo. |
| C4 | Cliente intenta reservar una clase finalizada. | Reserva rechazada. |
| C5 | Cliente intenta reservar clases con horarios traslapados. | Segunda reserva rechazada. |
| C6 | Cliente cancela dentro del tiempo permitido. | Reserva cancelada y cupo liberado. |
| C7 | Cliente intenta cancelar después del límite permitido. | Cancelación rechazada. |
| C8 | Administrador cancela la reserva de un cliente. | Reserva cancelada y visible en el historial. |

## Datos para la demostración

- Cliente al día: María Pérez.
- Cliente moroso: pendiente de identificar.
- Clase llena: pendiente de preparar o identificar.
- Clase finalizada: Pilates PRO.
- Clases con horarios traslapados: pendiente de preparar.
- Reserva dentro del límite de cancelación: pendiente de preparar.
- Reserva fuera del límite de cancelación: pendiente de preparar.

Los datos de prueba deben verificarse antes de realizar la defensa.

## Cómo ejecutar las pruebas

Para ejecutar las pruebas automáticas disponibles:

```bash
./mvnw test
```

Para comprobar que el proyecto compila:

```bash
./mvnw clean compile
```

Para generar el archivo ejecutable:

```bash
./mvnw clean package
```

También se realizan pruebas manuales desde el navegador para
verificar las reglas de negocio, los permisos de seguridad
y las funcionalidades del sistema.

## Repositorio

https://github.com/RcardoRL/Proyecto-Final-Gimnasio

## Observaciones

Las contraseñas se almacenan mediante BCrypt.

Las operaciones administrativas se encuentran protegidas
mediante Spring Security.

La cancelación de reservas no elimina los registros de la
base de datos, sino que modifica su estado para conservar
el historial del cliente.

El estado de morosidad se calcula automáticamente según
la fecha de vencimiento del último pago registrado.
