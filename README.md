# MotorMania

**Aplicación móvil Android para la administración de inventario y el control de movimientos de productos.**

**Nombre del proyecto:** MotorMania  

## Integrantes

- Adrián Galo López Ortega
- Ignacia Antonia Vásquez Erices

## 1. Descripción del proyecto y sus funcionalidades

MotorMania es una aplicación móvil desarrollada para apoyar la administración de productos e inventario de una bodega. Permite mantener información de productos, controlar sus existencias y registrar los movimientos realizados. La aplicación está construida con Kotlin y Jetpack Compose, utiliza Room para almacenar información localmente y Retrofit para consumir servicios REST.

### Funcionalidades principales

- **Acceso y administración de usuarios:** permite iniciar sesión, registrar usuarios y administrar perfiles.
- **Gestión de productos:** permite registrar, consultar, editar y eliminar productos.
- **Control de inventario:** mantiene las cantidades disponibles y permite trabajar con niveles de stock mínimo y stock objetivo.
- **Ubicación de productos:** organiza los productos por zona, repisa y estante, y permite consultar los productos según su ubicación.
- **Movimientos de inventario:** permite registrar y consultar ventas, consumos y reposiciones.
- **Actualización de existencias:** las ventas y los consumos descuentan unidades del inventario, mientras que las reposiciones aumentan las existencias. Estas operaciones se realizan mediante transacciones de Room.
- **Escáner QR:** utiliza la cámara del dispositivo para leer códigos y apoyar la búsqueda de información y los movimientos de productos.
- **Proveedores y productos asociados:** consulta proveedores y los productos relacionados con cada proveedor mediante el servicio REST del backend.
- **Noticias:** obtiene noticias en español relacionadas con repuestos y automóviles mediante NewsAPI.
- **Persistencia de sesión:** utiliza Preferences DataStore para conservar los datos de sesión del usuario.

## 2. Endpoints utilizados

La aplicación consume dos servicios REST: un backend propio para consultar proveedores y productos, y la API externa NewsAPI para obtener noticias. La información de usuarios, productos y movimientos gestionada localmente se almacena con Room; no corresponde a endpoints HTTP.

### 2.1. Backend propio: proveedores y productos

La configuración se encuentra en `app/src/main/java/com/example/motormania/data/remote/RetrofitInstance.kt`.

**URL base configurada actualmente:**

```text
http://localhost:8090/api/v1/
```

**Endpoints declarados en `ApiService.kt`:**

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/proveedores` | Obtiene el listado de proveedores. |
| GET | `/productos/proveedor/{id}` | Obtiene los productos asociados al proveedor indicado por su identificador. |

El segundo endpoint recibe el parámetro de ruta `id`, correspondiente al identificador del proveedor.

**Importante sobre la URL:** en el emulador estándar de Android Studio, `localhost` apunta al propio emulador. Para acceder a un backend que se ejecuta en el computador anfitrión, normalmente se debe configurar la dirección `10.0.2.2` y conservar el puerto y la ruta del backend:

```text
http://10.0.2.2:8090/api/v1/
```

En un dispositivo físico, se debe utilizar la dirección IP local del computador donde se ejecuta el backend. Ambos dispositivos deben estar conectados a la misma red y el backend debe aceptar conexiones en el puerto configurado.

### 2.2. API externa: NewsAPI

La integración está implementada en `NewsRetrofitInstance.kt` y `NewsApiService.kt`.

**URL base:**

```text
https://newsapi.org/
```

**Endpoint utilizado:**

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/v2/everything` | Busca noticias según los parámetros enviados. |

**Parámetros utilizados por la aplicación:**

| Parámetro | Valor predeterminado | Descripción |
|---|---|---|
| `q` | `repuestos autos` | Término de búsqueda. |
| `language` | `es` | Filtra noticias en español. |
| `sortBy` | `publishedAt` | Ordena por fecha de publicación. |
| `apiKey` | Debe configurarse | Clave de autenticación entregada por NewsAPI. |

La solicitud completa utiliza el endpoint `https://newsapi.org/v2/everything` junto con los parámetros anteriores. Es necesario contar con una API key válida de NewsAPI.

**Seguridad:** configura la clave fuera del código fuente y no la publiques en Git. En el código entregado se encontró una clave incorporada directamente en `NewsApiService.kt`; debe considerarse expuesta, revocarse o regenerarse desde NewsAPI y reemplazarse por un mecanismo de configuración seguro. Para una aplicación distribuida, es preferible que la clave se gestione desde un backend y no quede almacenada dentro del APK.

## 3. Tecnologías utilizadas

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal de desarrollo. |
| Jetpack Compose | Construcción de la interfaz de usuario. |
| Material 3 | Componentes y diseño visual. |
| Navigation Compose | Navegación entre pantallas. |
| ViewModel | Gestión del estado y la lógica de presentación. |
| Room | Persistencia local de usuarios, productos y movimientos. |
| Preferences DataStore | Almacenamiento de datos de sesión. |
| Retrofit y Gson | Consumo y conversión de datos de servicios REST. |
| CameraX | Acceso a la cámara del dispositivo. |
| ML Kit Barcode Scanning / ZXing | Lectura y procesamiento de códigos de barras y QR. |
| Coil | Carga de imágenes. |
| Kotlin Coroutines | Ejecución de operaciones asíncronas. |
| JUnit 5, MockK y Espresso | Pruebas unitarias y de interfaz. |
| Gradle Kotlin DSL | Configuración y compilación del proyecto. |

## 4. Arquitectura del proyecto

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

La base de datos local utiliza Room y se denomina `motormania_database`. Contiene las entidades correspondientes a usuarios, productos, ventas, reposiciones y consumos. La comunicación remota se realiza mediante Retrofit.

## 5. Requisitos previos

- Android Studio compatible con la versión de Android Gradle Plugin configurada en el proyecto.
- JDK compatible con la configuración de Gradle y Android Gradle Plugin del proyecto. El código de la aplicación tiene configurada compatibilidad Java 11 (`sourceCompatibility` y `targetCompatibility`).
- Android SDK correspondiente a `compileSdk 37` y las herramientas de compilación requeridas.
- Emulador o dispositivo Android con **Android 7.0 (API 24) o superior**.
- Conexión a Internet para utilizar los servicios remotos.
- Backend propio disponible en el puerto y dirección configurados para consultar proveedores y productos.
- API key válida de NewsAPI para la consulta de noticias.

## 6. Configuración, instalación y ejecución

### 6.1. Obtener el proyecto

Clona el repositorio:

```bash
git clone https://github.com/l-AndyNic-l/MotorMania.git
```

Abre la carpeta `MotorMania` desde Android Studio y espera a que finalice la sincronización de Gradle.

### 6.2. Configurar el backend

El archivo que contiene la URL base del backend es:

```text
app/src/main/java/com/example/motormania/data/remote/RetrofitInstance.kt
```

Ajusta la URL según dónde se ejecute el backend:

- **Emulador Android Studio:** utiliza `10.0.2.2` para acceder al computador anfitrión.
- **Dispositivo físico:** utiliza la IP local del computador que ejecuta el backend; ambos deben estar en la misma red.

Verifica que el backend esté iniciado, que escuche en el puerto `8090` (o el puerto que hayas configurado) y que exponga las rutas indicadas en la sección de endpoints.

### 6.3. Configurar NewsAPI

La integración se encuentra en:

```text
app/src/main/java/com/example/motormania/data/remote/NewsApiService.kt
```

Obtén una API key desde NewsAPI y configura su uso mediante un mecanismo seguro de configuración local o, preferentemente para producción, desde un backend. No agregues la clave al repositorio ni la escribas directamente en el código fuente. La implementación entregada contiene una clave incrustada que debe revocarse o regenerarse antes de utilizar o distribuir la aplicación.

### 6.4. Ejecutar la aplicación

1. Inicia un emulador Android o conecta un dispositivo con la depuración USB habilitada.
2. Selecciona la configuración de ejecución `app` en Android Studio.
3. Presiona **Run** para compilar e instalar la aplicación.

También puedes compilar desde una terminal ubicada en la raíz del proyecto:

**Windows:**

```bat
.\gradlew.bat assembleDebug
```

**macOS / Linux:**

```bash
./gradlew assembleDebug
```

El APK de depuración se genera normalmente en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 7. Base de datos local

La aplicación crea la base de datos `motormania_database` en el dispositivo mediante Room. Incluye las siguientes entidades:

- `usuarios`
- `productos`
- `ventas`
- `reposiciones`
- `consumos`

No es necesario instalar un motor de base de datos externo para utilizar la persistencia local de la aplicación.

## 8. Pruebas

El proyecto contiene pruebas instrumentadas de pantallas, incluyendo inicio de sesión, registro, productos, movimientos, reposiciones, consumos, lector QR y perfiles.

Para ejecutar las pruebas instrumentadas se necesita un emulador o dispositivo conectado:

**Windows:**

```bat
.\gradlew.bat connectedDebugAndroidTest
```

**macOS / Linux:**

```bash
./gradlew connectedDebugAndroidTest
```

Las dependencias de pruebas unitarias incluyen JUnit 5, MockK, Coroutines Test y Room Testing.

## 9. APK disponibles

El repositorio incluye compilaciones APK en las siguientes carpetas:

- `Apk Desarrollo/debug/app-debug.apk`: compilación de desarrollo.
- `Apk Produccion/release/app-release.apk`: compilación de producción.

---

**Proyecto:** MotorMania  
**Integrantes:** Adrián López e Ignacia Vásquez
