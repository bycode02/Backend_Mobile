# Gestión de Oportunidades — Backend

API REST (monolito Spring Boot) que centraliza los datos de la app Android
**Gestión de Oportunidades**, desarrollada para el caso DSY1105 *Gestión móvil de
oportunidades y activaciones corporativas*.

Repositorio de la app Android: https://github.com/bycode02/Caso_DSY1105_007D_Gestion_movil_de_oportunidades

## Integrantes

- Francisco Arce
- Bayron Mena

## Funcionalidades

- **Autenticación:** registro de usuarios (siempre con rol `VENDEDOR`) e inicio de sesión.
  Las contraseñas se guardan con hash y salt, nunca en texto plano.
- **Usuarios:** consulta de los ejecutivos, usados como responsables de las oportunidades.
- **Organizaciones:** empresas, municipalidades e instituciones (ficticias) responsables de los eventos.
  Permite consultar sus contactos y sus eventos.
- **Contactos:** personas ficticias de cada organización, con cargo, área, correo, teléfono,
  medio preferente y estado.
- **Eventos:** ferias, jornadas y actividades de una organización, con fecha, horario,
  comuna, región, público esperado y condiciones de participación.
- **Oportunidades:** registro, edición y eliminación, asociadas a un evento y a un responsable,
  con tipo, prioridad, potencial, estado y observaciones. Admite búsqueda y filtros.
  Al editarla se puede cambiar el responsable (encargado) por otro usuario activo.
- **Seguimiento e historial:** acciones de seguimiento de cada oportunidad (llamada, reunión,
  envío de propuesta, etc.), con próxima acción y fecha. Al registrar una acción se puede
  cambiar el estado de la oportunidad en la misma operación.
- **Validaciones y reglas de negocio:** campos obligatorios y catálogos (tipos, estados,
  áreas), correo único, y no se puede eliminar una organización con contactos o eventos,
  ni un evento con oportunidades.
- **Errores en JSON:** todas las respuestas de error usan el mismo formato, con un mensaje
  y, si corresponde, el error de cada campo.

## Endpoints

URL base: `http://localhost:8080` (desde el emulador de Android: `http://10.0.2.2:8080`).
Todas las fechas viajan como milisegundos (`Long`).

**API externa:** no se utiliza ninguna. Todos los endpoints son propios de este backend.

### Autenticación — `/api/auth`

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| POST | `/api/auth/registro` | Crea un usuario vendedor | 201 creado · 400 datos inválidos · 409 correo ya registrado |
| POST | `/api/auth/login` | Inicia sesión y devuelve el usuario | 200 · 401 correo o contraseña incorrectos |

### Usuarios — `/api/usuarios`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/usuarios` | Lista los usuarios |
| GET | `/api/usuarios/{id}` | Busca un usuario |

### Organizaciones — `/api/organizaciones`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/organizaciones?texto=` | Lista las organizaciones (filtro opcional por nombre) |
| GET | `/api/organizaciones/{id}` | Busca una organización |
| GET | `/api/organizaciones/{id}/contactos` | Contactos de la organización |
| GET | `/api/organizaciones/{id}/eventos` | Eventos de la organización |
| POST | `/api/organizaciones` | Crea una organización |
| PUT | `/api/organizaciones/{id}` | Actualiza una organización |
| DELETE | `/api/organizaciones/{id}` | Elimina (409 si tiene contactos o eventos) |

### Contactos — `/api/contactos`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/contactos?organizacionId=` | Lista los contactos (filtro opcional por organización) |
| GET | `/api/contactos/{id}` | Busca un contacto |
| POST | `/api/contactos` | Crea un contacto |
| PUT | `/api/contactos/{id}` | Actualiza un contacto |
| DELETE | `/api/contactos/{id}` | Elimina un contacto |

### Eventos — `/api/eventos`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/eventos?texto=&organizacionId=&desde=&hasta=` | Lista los eventos (filtros opcionales) |
| GET | `/api/eventos/{id}` | Busca un evento |
| POST | `/api/eventos` | Crea un evento |
| PUT | `/api/eventos/{id}` | Actualiza un evento |
| DELETE | `/api/eventos/{id}` | Elimina (409 si tiene oportunidades) |

### Oportunidades — `/api/oportunidades`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/oportunidades` | Lista las oportunidades, con filtros opcionales (ver abajo) |
| GET | `/api/oportunidades/{id}` | Busca una oportunidad |
| POST | `/api/oportunidades` | Crea una oportunidad |
| PUT | `/api/oportunidades/{id}` | Actualiza una oportunidad. El header opcional `X-Usuario-Id` indica quién hizo el cambio de estado. Permite cambiar el responsable (`responsableId`) por otro usuario activo |
| DELETE | `/api/oportunidades/{id}` | Elimina una oportunidad |

Filtros de `GET /api/oportunidades` (todos opcionales): `texto`, `estado`, `tipo`, `prioridad`,
`responsableId`, `organizacionId`, `comuna`, `region`, `desde`, `hasta`.

### Seguimiento — `/api`

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/seguimientos` | Todas las acciones de seguimiento |
| GET | `/api/oportunidades/{oportunidadId}/seguimientos` | Historial de una oportunidad |
| POST | `/api/oportunidades/{oportunidadId}/seguimientos` | Registra una acción (201). Si trae `nuevoEstado`, también cambia el estado de la oportunidad |

### Formato de error

```json
{ "mensaje": "Hay campos con errores", "errores": { "nombre": "Ingresa el nombre" } }
```

Códigos: 400 datos inválidos · 401 credenciales incorrectas · 404 no encontrado · 409 conflicto.

## Configuración y ejecución

### Requisitos

- Java 17 (JDK).
- XAMPP con MySQL/MariaDB (probado con MariaDB 10.4).
- No hace falta instalar Maven: el proyecto incluye el wrapper `mvnw`.

### 1. Base de datos

1. Abre el **XAMPP Control Panel** y presiona **Start** en **MySQL** (puerto 3306).
2. No hay que crear la base ni las tablas: al arrancar, el backend crea la base
   `mobile_backend` y sus tablas automáticamente.

Por defecto se conecta como `root` sin contraseña, igual que XAMPP. Si tu MySQL tiene otra
clave, defínela con las variables de entorno `DB_USER` y `DB_PASSWORD`.

La configuración está en `src/main/resources/application.properties`.

### 2. Ejecutar el backend

Desde IntelliJ IDEA: abre la carpeta del proyecto y ejecuta `MobileBackendApplication`.

O desde la terminal, en la carpeta del proyecto:

```bash
./mvnw spring-boot:run
```

En Windows (cmd o PowerShell): `mvnw.cmd spring-boot:run`.

El backend queda escuchando en `http://localhost:8080`. Para comprobarlo, abre
`http://localhost:8080/api/oportunidades` en el navegador: debe responder `[]` o una lista en JSON.

### 3. Conectar la app Android

La app usa `http://10.0.2.2:8080/`, que desde el emulador apunta al `localhost` del computador.
Con el backend y MySQL encendidos, basta con ejecutar la app en el emulador.

### Pruebas

```bash
./mvnw test
```

Las pruebas usan una base H2 en memoria, así que no necesitan XAMPP encendido.

## Tecnologías

Spring Boot 4.0.6 (Web MVC, Data JPA, Validation), Java 17, Maven, MariaDB/MySQL (XAMPP),
Hibernate, Lombok, JUnit 5 + MockMvc + H2 para las pruebas.

## Estructura

```
src/main/java/com/example/mobilebackend/
├── controller/   Endpoints REST (devuelven ResponseEntity)
├── service/      Reglas de negocio y conversión entidad ↔ DTO
├── repository/   Acceso a datos con Spring Data JPA
├── model/        Entidades JPA (tablas)
├── dto/          Objetos JSON de entrada y salida
├── exception/    Excepciones y manejador global de errores
├── security/     Hash de contraseñas
└── util/         Catálogos y utilidades
```

## Datos

Todos los datos usados en las pruebas y demostraciones son ficticios: nombres, correos,
teléfonos, organizaciones y costos.
