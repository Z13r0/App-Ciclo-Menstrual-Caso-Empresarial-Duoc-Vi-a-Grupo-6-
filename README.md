# myCiclo - Bitácora EVA (DSY1105, Grupo 6)

Aplicación Android nativa profesional desarrollada para la solución empresarial **myCiclo**: permite a las usuarias registrar las observaciones diarias del patrón microscópico de la saliva (EVA), visualizar la ventana fértil, regularidad y posibles anomalías del ciclo menstrual en un calendario interactivo con gráfica histórica, recibir recordatorios diarios configurables y consultar guías educativas con carruseles interactivos, búsqueda avanzada y sistema de favoritas.

Desarrollada en **Kotlin 2.0+** con **Jetpack Compose**, **Material 3** (modo claro/oscuro, tipografía *Plus Jakarta Sans* + *DM Sans* y diseño adaptativo), **MVVM**, **Room Database**, **Retrofit** y pruebas automatizadas con **JUnit 4 + Robolectric + Compose UI Test**.

---

## 🚀 Características Principales

### 🔐 Acceso Híbrido (Cuenta Supabase o Modo Local Privado)
- Pantalla de bienvenida rediseñada con selector segmentado (*Iniciar sesión* / *Crear cuenta*), validación inline y toggle de visibilidad de contraseña
- **Restricción de dominios permitidos (`EmailValidator`):** solo admite correos `@gmail.com`, `@outlook.com`, `@hotmail.com` y `@duocuc.cl` en registro, inicio de sesión y recuperación para prevenir abusos
- Opción **"Continuar sin cuenta (Modo local)"** para usar toda la aplicación de forma privada sin credenciales remotas
- Almacenamiento cifrado de tokens de sesión con AES-GCM (`AndroidKeyStore`) y tolerancia ante entornos sin proveedor criptográfico de hardware
- Reclamación automática de registros locales previos al vincular una cuenta

### 📝 Registro Diario y Bitácora EVA
- Hoja modal compartida (`RegistroObservationSheet`) accesible desde el botón flotante global (*Registrar*) o directamente al tocar un día del calendario
- Selectores de fecha Material 3 (`DatePickerDialog`) y tarjetas animadas para los patrones EVA (*Nulo*, *Medio*, *Alto*) con retroalimentación háptica
- Validación estricta de fechas con `FechaUtils` (`ResolverStyle.STRICT`, evitando fechas inválidas o futuras) y notas de hasta 1000 caracteres
- Captura de fotografías con cámara nativa (`TakePicture`) o selección sin permisos amplios mediante Android Photo Picker (`PickVisualMedia`)
- Decodificación muestreada (`Fotos.decodificarMuestra`) para evitar `OutOfMemoryError` y visor de foto ampliada con `ContentScale.Fit`
- Historial interactivo en *Bitácora* con búsqueda por notas/fecha, filtros por nivel EVA, edición y eliminación con confirmación

### 📅 Calendario Inteligente, Analítica y Exportación
- Tarjeta resumen con cálculo del día actual, fase del ciclo (*Menstruación*, *Fase folicular*, *Ventana EVA*, *Fase lútea*) y chip de regularidad (*Ciclo regular*, *Variación moderada*, *Irregularidad detectada*, *En observación*)
- **Detección de anomalías del ciclo (`CicloAnalisis`):** banner interactivo expandible que alerta sobre ciclos cortos (< 21 días), prolongados (> 35 días), variación elevada (> 7 días), ciclos en curso extendidos o ausencia prolongada de helecho
- **Gráfica de historial de duración:** gráfico de barras de los últimos ciclos registrados destacando en ámbar los intervalos atípicos frente al promedio
- **Exportación de resumen clínico:** generación y envío de un reporte estructurado mediante la hoja de compartir del sistema (`ACTION_SEND`)
- Vista mensual interactiva con navegación entre meses, botón rápido *Hoy* y hoja inferior de detalle por día con acceso directo a registrar o editar

### 📚 Contenido Educativo e Interactivo
- **Carrusel de guía rápida en 4 pasos** (`HorizontalPager`) con indicador animado y navegación paso a paso sobre el uso de EVA
- **Carrusel de Preguntas Frecuentes (FAQ)** con tarjetas interactivas que abren el detalle completo en una hoja modal
- Búsqueda en tiempo real por título/contenido, filtros por categoría (*Manual*, *Educación*, *Preguntas frecuentes*) y sistema persistente de favoritas
- Carga inmediata desde catálogo local de respaldo junto con sincronización remota (Spring Boot o Supabase) y timeouts acotados (2 s) para evitar bloqueos sin conexión

### ⏰ Notificaciones Configurables y Persistentes
- Pantalla de *Ajustes* con *TimePicker* nativo, activación/desactivación dinámica y sección de gestión de *Cuenta y privacidad*
- Ícono monocromático oficial (`ic_notificacion_myciclo`) y alarmas locales eficientes (`setInexactRepeating`) sin requerir permiso de alarma exacta
- **Reprogramación tras reinicio (`BootReceiver`):** restaura automáticamente el recordatorio diario al reiniciar el dispositivo (`ACTION_BOOT_COMPLETED`)

---

## 🏗️ Arquitectura y Tecnologías

### Stack Tecnológico
- **Lenguaje:** Kotlin 2.0+ (Target JVM 17)
- **UI Framework:** Jetpack Compose + Material 3 Design (temas Claro/Oscuro, edge-to-edge y soporte adaptativo `NavigationBar` / `NavigationRail`)
- **Navegación:** Navigation Compose con barra superior centrada y FAB global
- **Arquitectura:** MVVM (Model-View-ViewModel) + Capa de datos y análisis puro (`CicloAnalisis`)
- **Persistencia:** Room Database (almacenamiento local con migraciones explícitas) + SharedPreferences
- **Red:** Retrofit 2 + OkHttp (timeouts acotados) + Gson Converter
- **Notificaciones:** AlarmManager + NotificationChannel + BroadcastReceiver (`RecordatorioReceiver` y `BootReceiver`)
- **Asincronía:** Kotlin Coroutines & StateFlow
- **Pruebas:** JUnit 4, Robolectric 4.14.1, AndroidX Test Core y Compose UI Test

### Estructura del Proyecto
Organizado por módulos funcionales para mantenibilidad y colaboración:

```
com.myciclo.app/
├── MainActivity.kt                          # Punto de entrada, edge-to-edge, permisos y flujo híbrido Auth/Local
├── auth/                                    # Autenticación con Supabase y modo local
│   ├── AuthApi.kt                           # Llamadas a Supabase Auth
│   ├── AuthRepository.kt                    # Sesión, login, recuperación y reclamo de registros previos
│   ├── AuthScreen.kt                        # Pantalla de inicio de sesión y acceso local privado
│   ├── EmailValidator.kt                    # Validación estricta de dominios permitidos (@gmail.com, @outlook.com, @hotmail.com, @duocuc.cl)
│   └── SecureSessionStore.kt                # Sesión cifrada con AES-GCM y manejo resiliente de Keystore
├── navegacion/                              # Navegación y rutas
│   ├── Screen.kt                            # Rutas de navegación
│   └── AppNavegacion.kt                     # TopAppBar, NavigationBar/NavigationRail, FAB y hoja modal compartida
├── data/                                    # Base de datos local
│   └── AppDatabase.kt                       # Configuración Room y migraciones 2->3->4
├── ui/                                      # Tema y componentes compartidos
│   ├── theme/                               # Color.kt, Theme.kt (Plus Jakarta Sans + DM Sans, Shapes, Light/Dark)
│   └── componentes/                         # AvisoEva
├── util/                                    # Utilidades
│   └── FechaUtils.kt                        # Parseo y formateo estricto (ResolverStyle.STRICT)
├── notificaciones/                          # Sistema de notificaciones
│   ├── NotificacionHelper.kt                # Gestión de AlarmManager y canal de notificación
│   ├── RecordatorioReceiver.kt              # BroadcastReceiver de notificación diaria con ícono propio
│   ├── BootReceiver.kt                      # Reprogramación automática tras reiniciar el dispositivo
│   ├── AjustesScreen.kt                     # Configuración de hora, alarma y cuenta/privacidad
│   └── AjustesPreferences.kt                # Persistencia de ajustes y preferencia de modo local
├── registro/                                # Módulo de registro diario
│   ├── Nivel.kt                             # Enum de niveles EVA
│   ├── RegistroEntity.kt                    # Entidad Room (clave compuesta userId + fecha)
│   ├── RegistroDao.kt                       # Consultas Room por usuario
│   ├── RegistroRepository.kt                # Repositorio de datos
│   ├── RegistroViewModel.kt                 # ViewModel con búsqueda y filtros
│   ├── RegistroBottomSheet.kt               # Hoja modal compartida de creación/edición y visor de foto
│   ├── RegistroScreen.kt                    # Pantalla Bitácora con filtros y tarjetas de historial
│   └── Fotos.kt                             # Almacenamiento privado y decodificación muestreada
├── calendario/                              # Módulo de calendario y analítica
│   ├── VentanaFertil.kt                     # Cálculo de ventana fértil EVA
│   ├── FaseCiclo.kt                         # Cálculo de día y fase del ciclo
│   ├── CicloAnalisis.kt                     # Estadísticas, regularidad, detección de anomalías y resumen clínico
│   ├── CalendarioViewModel.kt               # ViewModel reactivo del calendario
│   └── CalendarioScreen.kt                  # Resumen, gráfica de ciclos, calendario mensual y detalle por día
└── contenido/                               # Módulo de contenido educativo
    ├── Guia.kt                              # Modelo de datos
    ├── ContenidoApi.kt                      # Cliente Retrofit con timeouts acotados (2 s)
    ├── ContenidoRepository.kt               # Repositorio híbrido (API + respaldo local)
    ├── ContenidoViewModel.kt                # ViewModel con carga local inmediata y filtros
    ├── ContenidoScreen.kt                   # Carrusel de pasos, carrusel FAQ, búsqueda y favoritas
    ├── FavoritasPreferences.kt              # Persistencia de favoritas
    ├── SupabaseApi.kt                       # API Supabase (opcional)
    └── SupabaseConfig.kt                    # Configuración Supabase

app/src/test/java/com/myciclo/app/
├── auth/
│   └── EmailValidatorTest.kt                # Validación de dominios permitidos, bloqueados y formatos inválidos
├── calendario/
│   ├── VentanaFertilTest.kt                 # Pruebas unitarias de ventana fértil
│   ├── FaseCicloTest.kt                     # Pruebas unitarias de día y fase del ciclo
│   ├── CicloAnalisisTest.kt                 # Pruebas de regularidad, anomalías y resumen clínico
│   └── CalendarioViewModelTest.kt           # Pruebas de reactividad Room -> CalendarioViewModel
├── registro/
│   └── RegistroViewModelTest.kt             # Validaciones de fechas/notas, búsqueda y filtros
├── contenido/
│   └── ContenidoViewModelTest.kt            # Respaldo offline, favoritas y búsqueda de guías
├── notificaciones/
│   └── NotificacionHelperTest.kt            # Programación, cancelación y BootReceiver
├── util/
│   └── FechaUtilsTest.kt                    # Validación estricta de fechas válidas e inválidas
└── e2e/
    └── MyCicloE2ETest.kt                    # Pruebas E2E (CUJs) con Robolectric + Compose UI Test
```

---

## 🌟 Funcionalidades Implementadas

### 📝 1. Registro Diario de Observaciones EVA — Benjamín Navarrete
- **Formulario Completo:** Registro de fecha, día de inicio del período, nivel de cristalización EVA observado y notas opcionales.
- **Captura de Fotografías:** Integración nativa con cámara (`TakePicture`) o selector del sistema (`PickVisualMedia`, Android Photo Picker sin permisos amplios). Las imágenes se almacenan exclusivamente en el almacenamiento interno privado del dispositivo.
- **Historial Interactivo:** Lista de observaciones pasadas con soporte para **edición** y **eliminación** con diálogo de confirmación.

### 📅 2. Calendario y Ventana Fértil EVA — Sebastián Cerda
- **Vista Mensual Interactiva:** Muestra cada día con código de color según el nivel EVA registrado.
- **Ventana Fértil Personalizada:** Aplica la regla del método EVA (ventana fértil activa desde el primer día con patrón de helecho hasta 8 días posteriores).
- **Identificación de Fase del Ciclo:** Determina automáticamente la fase actual (*Menstruación*, *Fase Folicular*, *Ventana EVA*, *Fase Lútea*).
- **Promedio de Duración del Ciclo:** Calcula la duración promedio en días basándose en los registros de inicio de período de meses anteriores.
- **Detalle de Día:** Al presionar un día se despliega un diálogo con las notas, patrón observado y foto adjunta.

### 📚 3. Guías Educativas y Notificaciones — Ignacio Vera (guías) y Sebastián Cerda (notificaciones)
- **Contenido Educativo:** Muestra guías sobre el uso del dispositivo EVA, interpretación de patrones, higiene y privacidad.
- **Conexión API REST & Fallback:** Pide el contenido a la API en Spring Boot (`GET /api/guias`). Si el servidor o la red no están disponibles, carga automáticamente las guías locales sin interrumpir a la usuaria.
- **Recordatorios Diarios Locales:** Alerta diaria programada a las **09:00 AM** mediante `AlarmManager` y `NotificationChannel`, solicitando los permisos adecuados en Android 13+.

---

## 🗂️ Planificación del equipo

La distribución de tareas y su avance están en el tablero del grupo:

**Tablero del equipo (Trello):** https://trello.com/b/2iiFx8F6/myciclo-dsy1105-grupo-6

**Espejo en Notion:** https://app.notion.com/p/a8743e87c537413c9450b2b77d31cd80

Copia versionada del tablero: [`docs/PLANIFICACION.md`](docs/PLANIFICACION.md)

52 tarjetas repartidas entre los tres integrantes, agrupadas en Backlog, Por hacer, En curso y Hecho, y etiquetadas por módulo del proyecto.

Cada tarjeta indica el integrante responsable y la carpeta del proyecto que toca. El reparto es el mismo
que aparece más abajo: registro para Benjamín, calendario para Sebastián, y contenido educativo y
notificaciones para Ignacio y Sebastián.

---

## 📌 Estado de las tareas del grupo

### 📝 Benjamín Navarrete - Módulo Registro
- [x] **Integración de `FechaUtils` en Formulario:** `RegistroScreen` valida con `FechaUtils.esValida()` y guarda en formato ISO (`yyyy-MM-dd`) en Room.
- [x] **Visor de Foto Ampliada:** la tarjeta del historial muestra una miniatura con `ContentScale.Crop` y al tocarla se abre ampliada con `ContentScale.Fit`, para no recortar el patrón.
- [x] **Filtro / Búsqueda en Historial:** filtrado por nivel de observación EVA desde el ViewModel (`filtroNivel`).

### 📅 Sebastián Cerda - Módulo Calendario
- [x] **Navegación entre Meses:** controles de mes anterior y siguiente en `CalendarioScreen`.
- [x] **Parseo Seguro con `FechaUtils`:** `FechaUtils.parsear(...)` en `CalendarioViewModel`.
- [x] **Indicadores de Regularidad:** se calcula el ciclo promedio y la variación en días, y se muestran en la cabecera del calendario.

### 📚 Ignacio Vera - Módulo Contenido & Notificaciones
- [x] **Búsqueda y Filtro de Guías:** barra de búsqueda en tiempo real y filtros por categoría, combinados con `combine` en `ContenidoViewModel`.
- [x] **Ajustes de Notificaciones:** `AjustesScreen` permite cambiar la hora del recordatorio o desactivarlo, y la preferencia se guarda.
- [x] **Guías Favoritas:** marcado de favoritas persistente mediante `FavoritasPreferences`.

### 🔭 Estado de mejoras técnicas
- [x] Completar modo oscuro y paleta semántica Material 3 en barra superior, navegación inferior/lateral y tarjetas.
- [x] Ampliar las pruebas unitarias a todos los módulos (calendario, análisis clínico, registro, contenido, notificaciones y validación estricta de fechas) y agregar pruebas E2E de flujos críticos de usuario con Robolectric + Compose UI Test.
- [x] Habilitar optimización R8/ProGuard (`isMinifyEnabled` e `isShrinkResources`) para compilaciones de producción.
- [ ] Llevar la autenticación y los ajustes al mismo patrón ViewModel que el resto de pantallas.
- [ ] Sincronizar los registros con el servidor para que el diario viaje entre dispositivos.

---
## 🔒 Privacidad y Seguridad

### Protección de Datos
- **Almacenamiento 100% Local:** Toda la información del ciclo se guarda exclusivamente en Room Database dentro del dispositivo
- **Aislamiento de Imágenes:** Fotografías almacenadas en directorio privado (`context.filesDir/images`), no accesible desde galería pública
- **Sin Respaldos Automáticos:** `android:allowBackup="false"` en AndroidManifest.xml para proteger datos íntimos
- **Permisos Mínimos (Play Policy):** Uso de Android Photo Picker (`PickVisualMedia`) sin permisos amplios de almacenamiento y recordatorios locales sin permiso innecesario de alarma exacta (`SCHEDULE_EXACT_ALARM`)

### Seguridad de Código
- Parseo estricto de fechas (`ResolverStyle.STRICT`) en `FechaUtils` y validación de rango en `RegistroViewModel` y `RegistroObservationSheet`
- Cifrado de sesión con AES-GCM y manejo seguro de fallos de `AndroidKeyStore`
- Fallback local inmediato cuando la API educativa no está disponible
- Reglas ProGuard/R8 configuradas para release y exclusión de credenciales del repositorio

---

## 🔌 Integración con Backend

### API Spring Boot (Desarrollo Local)
- **URL Base (Emulador):** `http://10.0.2.2:8080/api/`
- **Endpoint:** `GET /api/guias`
- **Uso:** Desarrollo y pruebas en emulador Android

### Supabase (Producción Opcional)
Para demostraciones en dispositivos reales sin servidor local:
- **Endpoint:** `GET https://<proyecto>.supabase.co/rest/v1/guias?select=*&order=id`
- **Activación:** Configurar URL y llave anon en `SupabaseConfig.kt`
- **Seguridad:** Solo usa llave `anon` con políticas RLS de solo lectura

### Estrategia de Fallback
1. **Primero:** Intenta API configurada (Supabase o Spring Boot)
2. **Si falla:** Carga guías locales automáticamente
3. **Resultado:** La app siempre funciona, sin interrupciones

---

## 🧪 Desarrollo y Compilación

### Requisitos del Sistema
- **Java:** 17, 21 o 22 (Java 25 NO es compatible)
- **Android Studio:** Koala o superior
- **Android SDK:** API 33+ (Android 13+)
- **Gradle:** 8.11.1 (configurado en wrapper)

### Compilación

#### APK Debug (Desarrollo)
```bash
# Script automatizado (Windows)
compile-android.bat

# O manualmente
./gradlew assembleDebug -x lint
```

#### APK Release (Producción)
```bash
# Script automatizado (Windows)
generar-apk-release.bat

# O manualmente
./gradlew assembleRelease
```

**Ubicación del APK:** `app/build/outputs/apk/release/app-release.apk`

### Pruebas Unitarias y E2E (Robolectric + Compose UI Test)
La suite incluye 31 pruebas unitarias y 4 pruebas E2E (CUJs) ejecutables en JVM sin necesidad de emulador:
```bash
./gradlew :app:testDebugUnitTest
# o si usas Gradle del sistema:
gradle :app:testDebugUnitTest
```

### Verificación de Firma
```bash
jarsigner -verify -verbose -certs app/build/outputs/apk/release/app-release.apk
```

---

## 📱 Instalación y Uso

### Instalación en Dispositivo
1. Abrir el proyecto en Android Studio
2. Conectar dispositivo físico o iniciar emulador (Android 13+)
3. Ejecutar `Run 'app'` o instalar el APK firmado

### Configuración Inicial
- Otorgar permisos de cámara y notificaciones cuando se soliciten
- Configurar hora del recordatorio en Ajustes (por defecto: 09:00 AM)
- Registrar primera observación para comenzar a usar el calendario

### Uso Principal
1. **Registrar:** Presionar botón "+" → Completar formulario → Guardar
2. **Ver Calendario:** Navegar por meses → Tocar día para ver detalle
3. **Aprender:** Ir a "Aprende" → Buscar/filtrar guías → Marcar favoritas
4. **Ajustes:** Botón ⚙️ en TopAppBar → Configurar notificaciones

---

## 🛠️ Scripts de Automatización

### compile-android.bat
Compila el APK debug con Java 21 configurado automáticamente.

### compile-backend.bat
Compila el backend Spring Boot (requiere Maven instalado).

### generar-apk-release.bat
Genera el APK firmado en modo release con verificación de firma.

---

## 📝 Notas para Desarrolladores

### Firma del APK
- Los archivos `myciclo-release.jks` y `keystore.properties` **NO están en el repositorio**
- Para generar APK firmado, copiar estos archivos del equipo del responsable de firma
- Configurar `keystore.properties` con las credenciales correctas
- Guardar copia de seguridad del keystore: si se pierde, no se puede volver a firmar con la misma llave

### Configuración de Java
- El proyecto compila con cualquier JDK entre la 17 y la 22. Con Java 25 el compilador de Kotlin 2.0.21 falla.
- El `gradle.properties` del repositorio NO fija ninguna ruta de Java a propósito: la ruta cambia en cada computador.
- Si tu Java por defecto no sirve, apunta al correcto en tu gradle personal (`~/.gradle/gradle.properties`) con `org.gradle.java.home`.
- NO agregues esa línea al `gradle.properties` del proyecto: le rompe el build a los demás.

### Lint
- Lint está deshabilitado en build para evitar problemas de file lock en Windows
- Para análisis de lint, ejecutar: `./gradlew lintDebug` manualmente

---

## 📄 Licencia

Proyecto desarrollado para el caso empresarial DSY1105, Grupo 6. Universidad Duoc UC.

---

## 👥 Equipo de Desarrollo

**Grupo 6 - DSY1105**
** Integrantes **
- Ignacio Vera
- Sebastian Cerda
- Benjamin Navarrete

## 🔐 Autenticación y datos reales

La aplicación incorpora autenticación por correo mediante Supabase Auth. Permite crear cuenta, iniciar sesión, renovar la sesión, cerrar sesión, solicitar recuperación de contraseña y establecer una nueva contraseña desde el deep link `myciclo://auth-callback`. La confirmación de correo debe estar activada en Supabase antes de usar el flujo en producción.

La sesión se guarda cifrada con AES-GCM y una clave del Android Keystore. La URL y la clave pública de Supabase se inyectan al compilar mediante `SUPABASE_URL` y `SUPABASE_ANON_KEY`; no deben escribirse en Kotlin ni subir credenciales privadas al repositorio. La clave `service_role` nunca debe estar dentro del APK.

El error más peligroso del prototipo era `fallbackToDestructiveMigration()`: podía borrar el diario cuando cambiaba el esquema. Fue reemplazado por una migración Room explícita. El entorno de desarrollo también requiere Android SDK configurado mediante `ANDROID_HOME` o `local.properties`.

**Importante:** el diario continúa siendo local en esta versión, pero sus filas están aisladas por `userId` y fecha. El login protege el acceso, pero aún no sincroniza registros entre dispositivos. Para habilitar sincronización real se debe implementar la API de `registros_ciclo`, ligar cada fila a `auth.uid()`, mantener RLS activa, usar bucket privado para fotos y agregar exportación y eliminación de cuenta. El SQL base está en `docs/supabase.sql` y la guía de despliegue en `docs/Configuracion de autenticacion para produccion.md`.

### Configuración rápida de desarrollo

```bash
export SUPABASE_URL=https://tu-proyecto.supabase.co
export SUPABASE_ANON_KEY=tu-clave-publica
./gradlew assembleDebug
```
