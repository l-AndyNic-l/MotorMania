# MotorMania

Aplicación móvil Android desarrollada en **Kotlin** y **Jetpack Compose**, enfocada en la administración de inventario y el control de movimientos de productos. Permite gestionar productos, registrar ventas, consumos y reposiciones, consultar existencias y organizar productos por ubicación dentro de una bodega.

## Características principales

- **Acceso de usuarios:** inicio de sesión, registro y administración de perfiles.
- **Gestión de productos:** registro, consulta, edición y eliminación de productos.
- **Control de inventario:** seguimiento de cantidades disponibles, stock mínimo y stock objetivo.
- **Ubicación de productos:** organización por zona, repisa y estante, con consulta por ubicación.
- **Movimientos de inventario:** registro y consulta de ventas, consumos y reposiciones.
- **Actualización de existencias:** las operaciones de venta y consumo descuentan unidades; las reposiciones aumentan el stock. Las operaciones se ejecutan mediante transacciones de Room.
- **Escáner QR:** lectura de códigos mediante la cámara para apoyar el acceso a información y los movimientos.
- **Proveedores:** consulta de proveedores y de los productos asociados mediante una API.
- **Noticias:** consulta de noticias relacionadas con repuestos y automóviles mediante NewsAPI.
- **Sesión de usuario:** persistencia de datos de sesión con Preferences DataStore.

## Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal |
| Jetpack Compose | Construcción de la interfaz de usuario |
| Material 3 | Componentes y diseño visual |
| Navigation Compose | Navegación entre pantallas |
| ViewModel | Gestión del estado de las pantallas |
| Room | Persistencia local de usuarios, productos y movimientos |
| Preferences DataStore | Almacenamiento de datos de sesión |
| Retrofit y Gson | Consumo de servicios REST |
| CameraX | Acceso a la cámara |
| ML Kit Barcode Scanning / ZXing | Lectura y procesamiento de códigos de barras y QR |
| Coil | Carga de imágenes |
| Kotlin Coroutines | Operaciones asíncronas |
| JUnit 5, MockK y Espresso | Pruebas unitarias y de interfaz |
| Gradle Kotlin DSL | Configuración y compilación del proyecto |

## Arquitectura del proyecto

El código se organiza por responsabilidades dentro del paquete `com.example.motormania`:

```text
app/src/main/java/com/example/motormania/
├── data/
│   ├── local/       # Base de datos Room, entidades y DAO
│   └── remote/      # Servicios Retrofit y configuración de APIs
├── model/           # Modelos y estados de interfaz
├── navigation/      # Rutas y navegación de la aplicación
├── repository/      # Acceso y coordinación de datos
├── sesion/          # Gestión de sesión con DataStore
├── ui/theme/        # Colores, tipografía y tema
├── utils/           # Utilidades de cámara y lector QR
├── view/            # Pantallas y componentes visuales
└── viewmodel/       # Lógica de presentación y estado
```

La persistencia local utiliza Room con las tablas de usuarios, productos, ventas, reposiciones y consumos. La comunicación remota está implementada con Retrofit: el servicio de proveedores/productos utiliza la dirección configurada en `RetrofitInstance.kt`, mientras que las noticias se obtienen desde NewsAPI.

## Requisitos

- Android Studio compatible con el Android Gradle Plugin del proyecto.
- JDK 11 para la compatibilidad de compilación configurada.
- Android SDK y herramientas de compilación correspondientes a `compileSdk 37`.
- Un emulador o dispositivo Android con **Android 7.0 (API 24) o superior**.
- Conexión a Internet para las funciones que consumen servicios remotos.
- Servicio backend disponible para las consultas de proveedores y productos.

## Instalación y ejecución

1. Clona el repositorio o descarga el proyecto.

   ```bash
   git clone https://github.com/l-AndyNic-l/MotorMania
   ```

2. Abre la carpeta `MotorMania` desde Android Studio.
3. Espera a que Gradle sincronice las dependencias.
4. Configura las direcciones de los servicios remotos según tu entorno (ver la sección siguiente).
5. Selecciona un emulador o conecta un dispositivo Android con la depuración USB habilitada.
6. Ejecuta la configuración `app` desde Android Studio.

También puedes compilar desde la terminal ubicada en la raíz del proyecto:

```bash
# Windows
.\gradlew.bat assembleDebug

# macOS / Linux
./gradlew assembleDebug
```

El APK de depuración se genera normalmente en `app/build/outputs/apk/debug/`.

## Configuración de servicios externos

### API de proveedores y productos

La URL base se encuentra en:

```text
app/src/main/java/com/example/motormania/data/remote/RetrofitInstance.kt
```

Actualmente el proyecto tiene configurada esta dirección base:

```text
http://localhost:8090/api/v1/
```

**Importante:** `localhost` dentro de un emulador o teléfono Android apunta al propio dispositivo, no al computador donde se ejecuta el backend. Para el emulador estándar de Android Studio normalmente se utiliza `10.0.2.2` para acceder al equipo anfitrión. En un dispositivo físico, configura la IP local del computador y asegúrate de que ambos estén en la misma red. El backend debe estar escuchando en el puerto correspondiente.

Los endpoints declarados en `ApiService.kt` son:

- `GET /proveedores`
- `GET /productos/proveedor/{id}`

### Noticias (NewsAPI)

La integración se encuentra en `NewsRetrofitInstance.kt` y `NewsApiService.kt`. El servicio consulta `https://newsapi.org/v2/everything` con idioma español y el término de búsqueda predeterminado `repuestos autos`.

Configura tu propia API key de NewsAPI fuera del código fuente (por ejemplo, mediante configuración local de Gradle/BuildConfig o un mecanismo seguro de backend). No publiques claves en Git ni reutilices una clave que ya haya sido expuesta en el repositorio.

## Base de datos local

La aplicación utiliza Room y crea una base de datos local llamada `motormania_database`. Incluye las siguientes entidades:

- `usuarios`
- `productos`
- `ventas`
- `reposiciones`
- `consumos`

La base de datos se crea en el dispositivo al utilizar la aplicación. Los datos locales no requieren instalar un motor de base de datos externo.

## Pruebas

El proyecto contiene pruebas instrumentadas de pantallas, incluyendo inicio de sesión, registro, productos, movimientos, reposiciones, consumos, lector QR y perfiles. Para ejecutar las pruebas instrumentadas desde la terminal:

```bash
# Windows
.\gradlew.bat connectedDebugAndroidTest

# macOS / Linux
./gradlew connectedDebugAndroidTest
```

Se necesita un emulador o dispositivo conectado. Las dependencias de pruebas unitarias incluyen JUnit 5, MockK, Coroutines Test y Room Testing.

## APK

El proyecto incluye carpetas con compilaciones APK:

- `Apk Desarrollo/`: compilación de desarrollo (`app-debug.apk`).
- `Apk Produccion/`: compilación de producción (`app-release.apk`).

Para generar nuevas compilaciones, utiliza las tareas `assembleDebug` o `assembleRelease` desde Gradle. Para distribuir una versión release, configura correctamente la firma de la aplicación y conserva las credenciales de firma de forma privada.

## Seguridad antes de publicar

- No incluyas claves de API, contraseñas ni archivos de firma privados en el repositorio.
- El proyecto contiene actualmente material sensible de configuración/firma y una clave de NewsAPI incorporada en el código. Retíralos del control de versiones, rota o reemplaza las credenciales expuestas y utiliza variables/configuración local segura.
- Revisa las credenciales de demostración y los datos iniciales de administrador antes de distribuir la aplicación.
- `usesCleartextTraffic` está habilitado en el manifiesto; para producción, prefiere HTTPS y deshabilita el tráfico HTTP sin cifrar cuando el backend lo permita.

## Estado del proyecto

Este README describe la estructura y las integraciones encontradas en el código fuente entregado. Las funciones que dependen de proveedores, productos o noticias requieren que los respectivos servicios externos estén disponibles y correctamente configurados.
