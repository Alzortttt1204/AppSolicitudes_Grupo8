# AppSolicitudes_Grupo8

**SoliTrack**: app Android del caso **DSY1105-005D** (Duoc UC): *Gestión móvil y seguimiento de solicitudes de
clientes*. Permite registrar, listar, editar y eliminar solicitudes, que se guardan en un
**microservicio propio en Spring Boot**. Los usuarios inician sesión, se registran y recuperan su
contraseña contra un **segundo microservicio de usuarios**, que maneja **4 roles**. Además, muestra
el **tipo de cambio del día** obtenido desde una **API externa**.

Todos los datos son **ficticios** (solicitudes, fotos y usuarios de prueba).

## 1. Nombre del proyecto

**AppSolicitudes_Grupo8**: app móvil (`app-movil/`) + microservicios `ms-solicitudes`
(`ms-solicitudes/`) y `ms-usuarios` (`ms-usuarios/`).

## 2. Integrantes

| Integrante | Tareas |
|---|---|
| Bastian Alarcon | Microservicio `ms-solicitudes` (Spring Boot + H2), estructura MVVM de la app, integración con el microservicio (Retrofit, CRUD), consumo de la API externa, firma del APK (`.jks`) |
| Ignacio Hidalgo | Pruebas unitarias (Kotest + MockK), configuración de la firma (`keystore.properties.example`), README y planificación en Trello |

Planificación en Trello: https://trello.com/b/gEZQVUK8/dsy1105-app-solicitudes-ev-parcial-4

## 3. Funcionalidades

### Identidad visual

- **Nombre:** *SoliTrack* (de *solicitud* + *track*, seguimiento), con el lema *Gestión de
  solicitudes* (`res/values/strings.xml`).
- **Logo propio:** un portapapeles (la solicitud) con un check turquesa (solicitud atendida). Es un
  dibujo vectorial, así que se ve nítido en cualquier pantalla:
  - `res/drawable/ic_launcher_background.xml` y `ic_launcher_foreground.xml`: ícono adaptativo
    de la app.
  - `res/drawable/ic_launcher_monochrome.xml`: versión de un color para los íconos temáticos de
    Android 13+.
  - `res/drawable/logo_solitrack.xml`: el logo dentro de la app (login y barra del menú).
- **Colores propios** (`ui/theme/Color.kt`): azules (marca y botones) y turquesa (acento y
  check), con Material Design 3. La app no usa los colores del fondo de pantalla (*dynamic color*),
  para mantener siempre la identidad.


- **Login** con correo y clave contra el microservicio `ms-usuarios` (claves guardadas con hash
  PBKDF2, nunca en texto plano).
- **Crear cuenta** (registro): nombre, correo, teléfono opcional, clave, confirmación y respuesta
  a la pregunta de seguridad. Toda cuenta nueva parte como **Cliente**.
- **Recuperar contraseña** respondiendo la pregunta de seguridad (*¿Nombre de tu primera
  mascota?*).
- **Mi perfil**: editar nombre y teléfono.
- **4 roles** con permisos distintos (ver tabla abajo). El menú muestra solo los botones que el
  rol permite.
- **Usuarios y roles** (solo administrador): lista de usuarios, cambiar el rol y eliminar.
- **Menú principal** con una tarjeta del **tipo de cambio del día** (dólar y euro en pesos
  chilenos), obtenida de la API externa.
- **Lista de solicitudes** traída del microservicio (GET): código, título, categoría, estado,
  fecha y quién la creó. El **cliente solo ve las suyas**; técnico, supervisor y administrador ven
  todas.
- **Registrar solicitud** (POST): título, descripción, categoría y servicio. El microservicio
  genera el código `SOL-XXXXXXXX`, el estado **Recibida** y la fecha.
- **Editar solicitud** (PUT): al tocarla en la lista se abre el formulario con sus datos.
- **Eliminar solicitud** (DELETE): botón *Eliminar* en el formulario de edición.
- **Cambiar estado** (técnico y administrador): *Recibida → En proceso → Resuelta → Cerrada*.
- **Resumen por estado** en la lista (supervisor y administrador).
- **Sin conexión**: la app guarda una copia de las solicitudes en el teléfono con **Room**
  (SQLite). Si el microservicio no responde, muestra esa copia con un aviso.
- **Evidencia**: foto con la **cámara** o imagen de la **galería**.
- **Validaciones** con ícono y mensaje de error en cada campo (en la app y en el microservicio).
- **Animaciones** en la navegación, la lista y la foto de evidencia.

### Roles

| Rol | Qué puede hacer |
|---|---|
| Cliente | Crear solicitudes, y ver, editar y eliminar las suyas |
| Técnico | Ver todas las solicitudes y cambiar su estado (no las edita) |
| Supervisor | Ver todas las solicitudes y el resumen por estado (solo lectura) |
| Administrador | Todo lo anterior, editar o eliminar cualquier solicitud, y gestionar usuarios y roles |

En la app, `Rol` es una `sealed class` con una subclase por rol (**herencia**). Cada subclase
define sus propios `permisos()` y la pantalla solo pregunta `rol.puede(permiso)`, sin saber qué rol
es (**polimorfismo**). En `ms-usuarios`, el rol se revisa de nuevo en el servidor.

### Manejo de errores

Los ViewModels capturan **excepciones específicas** (usuarios, solicitudes y tipo de cambio):

- `HttpException` (Retrofit): el servidor respondió con un error. Según el código se muestra un
  mensaje (401 credenciales incorrectas, 403 sin permiso, 409 correo repetido, etc.).
- `IOException`: no hubo respuesta (microservicio apagado o sin red). Se muestra *No se pudo
  conectar con el servidor* o, en la lista de solicitudes, la copia guardada en Room.

### Persistencia local (Room)

- `data/local/SolicitudEntity`: entidad (tabla `solicitudes_guardadas`).
- `data/local/SolicitudDao`: consultas (`todas`, `deUsuario`) y reemplazo dentro de una
  `@Transaction`.
- `data/local/BaseDatosLocal`: la base de datos (archivo `solicitudes_local.db`, un solo objeto
  para toda la app).

Cada vez que la lista llega del servidor, `SolicitudRepository` la guarda en Room. Sin conexión,
la lee desde ahí (un cliente solo ve su propia copia).

En `ms-usuarios` cada error es una subclase de `UsuarioException` que sabe qué código HTTP
devolver, y un `@RestControllerAdvice` los responde a todos con el formato `{"mensaje": ...}`.
## 4. Endpoints utilizados

### Microservicio propio `ms-solicitudes` (Spring Boot, puerto 8080)

| Método | Endpoint | Qué hace | Respuesta |
|---|---|---|---|
| GET | `/api/solicitudes` | Lista todas las solicitudes (las más nuevas primero) | 200 |
| GET | `/api/solicitudes?usuarioId=4` | Solo las solicitudes que creó ese usuario | 200 |
| GET | `/api/solicitudes/{id}` | Busca una solicitud | 200 o 404 |
| POST | `/api/solicitudes` | Crea una solicitud (código, estado y fecha los pone el servidor) | 201 o 400 |
| PUT | `/api/solicitudes/{id}` | Edita título, descripción, categoría, servicio y evidencia | 200, 400 o 404 |
| PUT | `/api/solicitudes/{id}/estado?estado=En proceso` | Cambia el estado (Recibida, En proceso, Resuelta, Cerrada) | 200, 400 o 404 |
| DELETE | `/api/solicitudes/{id}` | Elimina una solicitud | 204 o 404 |

Al crear, la app envía `usuarioId` y `usuarioNombre` de quien inició sesión. Las solicitudes
creadas antes de esta versión no tienen dueño y solo las ven técnico, supervisor y administrador.

La app usa `http://10.0.2.2:8080/`, porque `10.0.2.2` es el `localhost` del computador visto
desde el emulador.

### Microservicio propio `ms-usuarios` (Spring Boot, puerto 8081)

| Método | Endpoint | Qué hace | Respuesta |
|---|---|---|---|
| POST | `/api/usuarios/registro` | Crea una cuenta con rol Cliente | 201, 400 o 409 (correo repetido) |
| POST | `/api/usuarios/login` | Inicia sesión con correo y clave | 200, 400 o 401 |
| POST | `/api/usuarios/recuperar` | Cambia la clave si la respuesta de seguridad coincide | 204, 400 o 401 |
| GET | `/api/usuarios/{id}` | Datos de un usuario (el propio, o cualquiera si es administrador) | 200, 403 o 404 |
| PUT | `/api/usuarios/{id}` | Edita nombre y teléfono (el propio, o cualquiera si es administrador) | 200, 400, 403 o 404 |
| GET | `/api/usuarios` | Lista todos los usuarios (solo administrador) | 200 o 403 |
| PUT | `/api/usuarios/{id}/rol?rol=TECNICO` | Cambia el rol (solo administrador) | 200, 400, 403 o 404 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario (solo administrador, no a sí mismo) | 204, 403 o 404 |

Quien hace la petición se identifica con el header `X-Usuario-Id`. La app usa
`http://10.0.2.2:8081/`. Nunca se devuelve la clave ni la respuesta de seguridad.

**Usuarios de prueba** (se crean solos la primera vez; respuesta de seguridad: `firulais`):

| Correo | Clave | Rol |
|---|---|---|
| `admin@demo.cl` | `admin123` | Administrador |
| `supervisor@demo.cl` | `super123` | Supervisor |
| `tecnico@demo.cl` | `tecnico123` | Técnico |
| `cliente@demo.cl` | `cliente123` | Cliente |

### API externa

| Método | Endpoint | Qué se usa |
|---|---|---|
| GET | `https://open.er-api.com/v6/latest/USD` | `rates.CLP` (pesos por dólar) y `rates.EUR` (para calcular el euro en pesos) |

Es una API pública, sin clave. Se consume con Retrofit y se muestra en el menú, separada del
microservicio.

## 5. Pasos para ejecutar

### Requisitos

- Android Studio con un emulador (API 26 o superior).
- **JDK 17 o 21** para el microservicio. En Android Studio: *Settings → Build, Execution,
  Deployment → Build Tools → Gradle → Gradle JDK = 21*.

### 5.1 Microservicios (primero)

Con IntelliJ: abrir la carpeta `ms-solicitudes` y ejecutar `MsSolicitudesApplication`.

O desde una terminal, dentro de `ms-solicitudes`:

```bash
./mvnw spring-boot:run
```

Queda en `http://localhost:8080/api/solicitudes`. La base **H2** se guarda en el archivo
`ms-solicitudes/data/solicitudesdb` y se crea sola. Para ver la tabla:
`http://localhost:8080/h2-console` (JDBC URL `jdbc:h2:file:./data/solicitudesdb`, usuario `sa`,
sin clave).

Lo mismo con `ms-usuarios` (ejecutar `MsUsuariosApplication`, o `./mvnw spring-boot:run` dentro
de `ms-usuarios`). Queda en `http://localhost:8081/api/usuarios`, con su base H2 en
`ms-usuarios/data/usuariosdb` (consola en `http://localhost:8081/h2-console`, JDBC URL
`jdbc:h2:file:./data/usuariosdb`).

### 5.2 App móvil

1. Abrir la carpeta `app-movil` en Android Studio y esperar la sincronización de Gradle.
2. Con **los dos** microservicios corriendo, ejecutar la app en el emulador.
3. Ingresar con uno de los usuarios de prueba (por ejemplo **admin@demo.cl** / **admin123**) o
   crear una cuenta nueva.

### 5.3 Pruebas unitarias

En Android Studio: clic derecho en `app/src/test/java` → *Run 'Tests in solicitudes'*. Para ver
la cobertura: *Run with Coverage*.

O desde una terminal, dentro de `app-movil`:

```bash
./gradlew testDebugUnitTest createDebugUnitTestCoverageReport
```

El reporte queda en `app/build/reports/coverage/test/debug/index.html`.

| Archivo | Qué prueba | Qué se simula (MockK) |
|---|---|---|
| `SolicitudViewModelTest` | Carga de la lista, validaciones, guardar (POST y PUT), eliminar y errores de conexión | `SolicitudRepository` |
| `SolicitudRolesTest` | Qué lista y qué permisos tiene cada rol, dueño de la solicitud, cambiar estado, resumen y modo sin conexión | `SolicitudRepository` |
| `SolicitudRoomTest` | Guardar en Room lo que llega del servidor, leer la copia sin conexión y la transacción del DAO | `ApiService` y `SolicitudDao` |
| `TipoCambioViewModelTest` | Cálculo del dólar y del euro en pesos, errores de la API (sin red y código HTTP) y reintento | `TipoCambioRepository` |
| `LoginViewModelTest` | Validaciones, login correcto, 401, otro error HTTP y sin conexión | `UsuarioRepository` |
| `RegistroRecuperarViewModelTest` | Registro (validaciones, éxito, 409, 400, sin red) y recuperar contraseña (éxito, 401, sin red) | `UsuarioRepository` |
| `PerfilUsuariosViewModelTest` | Sesión y permisos, editar perfil, y lista / cambio de rol / eliminación del administrador | `UsuarioRepository` |
| `RolTest` | Permisos de cada rol (herencia y polimorfismo) y conversión desde el texto del servidor | Nada |
| `ValidacionesTest` | Reglas de correo, teléfono, clave y confirmación; mensajes por código HTTP | Nada |
| `RepositoryTest` | Que cada repositorio llame al endpoint correcto | `ApiService` y `TipoCambioApiService` |
| `UsuarioRepositoryTest` | Llamadas a `ms-usuarios` y que las respuestas 204 fallidas lancen `HttpException` | `UsuarioApiService` |

Resultado: **100 pruebas OK**. Cobertura de líneas: **99 %** en `viewmodel` y `data/model`,
**97 %** en `repository` y **82 %** en `remote`; **96 %** de toda la lógica escrita a mano. No se
cuentan las pantallas (`ui`), porque son interfaz, ni el código que Room genera solo
(`*_Impl`).

## 6. APK firmado y llave `.jks`

- Llave: `app-movil/keystore/solicitudes.jks` (alias `solicitudes`).
- Configuración de la firma: bloque `signingConfigs` en `app-movil/app/build.gradle.kts`. Las
  claves se leen de `app-movil/keystore.properties`, que **no se sube** a GitHub (ver
  `keystore.properties.example`).
- APK firmado: `app-movil/app/release/app-release.apk`.

Cómo se generó:

1. Se creó la llave con `keytool` (RSA 2048, válida por 10 000 días), dentro de `app-movil`:

   ```bash
   keytool -genkeypair -keystore keystore/solicitudes.jks -alias solicitudes -keyalg RSA -keysize 2048 -validity 10000
   ```

2. Se copió `keystore.properties.example` a `keystore.properties` y se escribieron las claves.
3. Se generó el APK firmado con la variante **release** (usa el `signingConfigs` del
   `build.gradle.kts`):

   ```bash
   ./gradlew assembleRelease
   ```

   El APK sale en `app/build/outputs/apk/release/` y se copió a `app/release/app-release.apk`.

En Android Studio se obtiene lo mismo con *Build → Generate Signed App Bundle or APK → APK*,
eligiendo la llave `keystore/solicitudes.jks`, el alias `solicitudes` y la variante **release**.

### Capturas

**Llave `.jks`** (`keystore/solicitudes.jks`, vista con `keytool -list -v`):

![Llave solicitudes.jks](docs/captura_jks.png)

**APK firmado** (`app/release/app-release.apk`, verificado con `apksigner`):

![APK firmado verificado con apksigner](docs/captura_apk_firmado.png)

La huella SHA-256 de la llave (`8F:BE:04:3D…`) es la misma del certificado con que se firmó el
APK (`8fbe043d…`).

### Evidencia de la firma

Verificación del APK con `apksigner` (Android SDK build-tools):

```text
> apksigner verify --verbose --print-certs app/release/app-release.apk
Verifies
Verified using v2 scheme (APK Signature Scheme v2): true
Number of signers: 1
Signer #1 certificate DN: CN=AppSolicitudes Grupo8, OU=DSY1105, O=Duoc UC, L=Santiago, C=CL
Signer #1 certificate SHA-256 digest: 8fbe043d18146bc4cd7f918cee52ee09c44a0852ebc9de0bf8d5b14a8a953c32
```

Los datos del certificado (`CN=AppSolicitudes Grupo8, OU=DSY1105…`) son los mismos de la llave
`solicitudes.jks`, así que el APK quedó firmado con ella.

## Estructura

```
app-movil/app/src/main/java/com/example/solicitudes/
├── data/model/      Solicitud, TipoCambio, Usuario, Rol (sealed class) + Permiso, peticiones y UiState
├── data/local/      Room: SolicitudEntity, SolicitudDao, BaseDatosLocal
├── remote/          ApiService, UsuarioApiService, TipoCambioApiService, RetrofitInstance, ErroresApi
├── repository/      SolicitudRepository, UsuarioRepository, TipoCambioRepository
├── viewmodel/       Sesion, Login, Registro, Recuperar, Perfil, Usuarios, Solicitud y TipoCambio
│                    ViewModel, más Validaciones
├── ui/screens/      Login, Registro, RecuperarClave, Menu, Perfil, Usuarios, ListaSolicitudes y
│                    SolicitudForm Screen, más CampoTexto (campo reutilizable)
├── ui/theme/        Colores y tema
├── navigation/      AppNavigation (login / registro / recuperar → menú → lista, formulario,
│                    perfil, usuarios)
└── MainActivity.kt

ms-solicitudes/src/main/java/cl/duoc/solicitudes/
├── model/           Solicitud (entidad JPA, tabla "solicitudes")
├── repository/      SolicitudRepository (JpaRepository)
├── service/         SolicitudService (lógica: código, estado inicial, fecha)
├── controller/      SolicitudController (endpoints REST)
└── MsSolicitudesApplication.java

ms-usuarios/src/main/java/cl/duoc/usuarios/
├── model/           Usuario (entidad JPA, tabla "usuarios") y Rol (enum)
├── dto/             RegistroRequest, LoginRequest, RecuperarRequest, PerfilRequest, UsuarioResponse
├── repository/      UsuarioRepository (JpaRepository)
├── service/         UsuarioService (reglas y permisos por rol), HashClave (PBKDF2)
├── exception/       UsuarioException y sus subclases, ManejadorErrores (@RestControllerAdvice)
├── config/          DatosIniciales (usuarios de prueba)
├── controller/      UsuarioController (endpoints REST)
└── MsUsuariosApplication.java
```

Flujo de datos: Pantalla → ViewModel → Repository → Retrofit (`ApiService`) → Controller →
Service → JpaRepository → H2. El Repository además guarda la respuesta en Room (`SolicitudDao`)
y la lee desde ahí cuando no hay conexión.
