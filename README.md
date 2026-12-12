# Ruta Campus - Carpooling Estudiantil ITQ 🚗🎓

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** Instituto Tecnológico de Querétaro (TecNM Campus Querétaro)  
**Periodo:** Agosto - Diciembre 2026  
**PRD Seleccionado:** PRD 3 - Ruta Campus: Carpooling Estudiantil ITQ  
**Fecha Límite de Entrega:** Viernes 11 de Diciembre de 2026  

---

## 1. Título y Datos del Proyecto

* **Nombre de la Aplicación:** Ruta Campus - Carpooling Estudiantil ITQ
* **PRD:** Opción 3 (Ruta Campus: Carpooling Estudiantil ITQ)
* **Estudiante / Equipo:** Comunidad Estudiantil ITQ
* **Carrera:** Ingeniería en Sistemas Computacionales / Ingeniería Electrónica
* **Docente:** Tópicos Avanzados de Programación (SCD-1027)
* **Periodo Escolar:** Agosto - Diciembre 2026

---

## 2. Visión General y Roles de Usuario

**Ruta Campus** es una solución móvil nativa diseñada exclusivamente para la comunidad del **Instituto Tecnológico de Querétaro (ITQ)**. Su objetivo principal es facilitar traslados seguros, económicos y ecológicos desde distintos puntos de la Zona Metropolitana de Querétaro hacia los planteles de la institución (**ITQ Campus Centro** e **ITQ Campus Norte / Juriquilla**).

### Roles de Usuario Implementados:

1. **Conductor (Estudiante/Docente con vehículo):**
   * Publica trayectos indicando punto de origen (Plaza del Parque, Pie de la Cuesta, Zaragoza, Juriquilla, etc.), campus destino, hora de salida, asientos disponibles (1 a 6) y contribución sugerida.
   * Administra las solicitudes de reservación recibidas por parte de otros estudiantes.
   * Aprueba o rechaza solicitudes en tiempo real.
   * Inicia el viaje ("En Camino"), transmite y simula coordenadas GPS en tiempo real y confirma la llegada al campus ("Completado").

2. **Pasajero (Estudiante/Docente):**
   * Explora los trayectos disponibles filtrados por disponibilidad de asientos, hora y campus de destino.
   * Solicita lugar indicando su punto de abordaje sugerido.
   * Monitorea el estatus de su solicitud (Pendiente, Aceptada, Rechazada).
   * Rastrea la ubicación del vehículo en tiempo real sobre un mapa interactivo de Google Maps.

---

## 3. Matriz de Requisitos Técnicos

| Módulo / Requisito | Servicio / API Nativa | Descripción de Implementación |
| :--- | :--- | :--- |
| **Autenticación Segura** | Firebase Auth / AuthRepository | Validación estricta de correo institucional (`@queretaro.tecnm.mx` / `@tecnm.mx`). Incluye botones de Acceso Rápido Demo. |
| **Persistencia NoSQL** | Cloud Firestore / ViajesRepository | Almacenamiento en colecciones `usuarios`, `viajes` y `solicitudes` con sincronización reactiva en tiempo real y fallback local. |
| **Ubicación & Guiado GPS** | Google Maps SDK + Location Services | Renderizado de mapas, marcadores vectoriales interactivos de origen/destino y seguimiento de posición en tiempo real. |
| **Notificaciones Instantáneas** | Firebase Cloud Messaging (FCM) + NotificationHelper | Alertas prioritarias (`carpooling_channel`) al solicitar asiento, actualizar estatus o iniciar/completar un trayecto. |
| **Arquitectura de Software** | Patrón MVVM en Java | Separación de responsabilidades con `ViewModel`, `LiveData`, `Repository`, ViewBinding / XML layouts y `ThemePreferences` (Modo Oscuro/Claro). |
| **Pruebas Automatizadas** | JUnit 4 + Espresso | Suite de pruebas unitarias locales (validación de correo, modelo de viajes) y pruebas instrumentalizadas de interfaz (Espresso). |

---

## 4. Demostración Visual

### Flujos Principales de la Aplicación (Capturas de Pantalla e Interfaz):

```text
┌─────────────────────────┐   ┌─────────────────────────┐   ┌─────────────────────────┐
│   Inicio de Sesión      │   │  Dashboard Principal    │   │ Detalle & Rastreo GPS   │
├─────────────────────────┤   ├─────────────────────────┤   ├─────────────────────────┤
│ [ Logo Ruta Campus ]    │   │ Tab: Buscar Viajes      │   │ [ Mapa Interactivo ]    │
│ Correo Institucional    │   │ Tab: Mis Trayectos      │   │ Origen -> Destino       │
│ Contraseña              │   │ Tab: Mis Solicitudes    │   │ Conductor: Carlos M.    │
│                         │   │                         │   │ Vehículo: Versa Gris    │
│ [ Iniciar Sesión ]      │   │ Lista de Viajes:        │   │ Ubicación Realtime 📍  │
│                         │   │ 🚘 Plaza del Parque ->  │   │                         │
│ [ Demo Conductor ]      │   │    ITQ Campus Centro    │   │ [ Solicitar Asiento ]   │
│ [ Demo Pasajero ]       │   │    4 asientos libres    │   │ [ Iniciar / Finalizar ] │
└─────────────────────────┘   └─────────────────────────┘   └─────────────────────────┘
```

* **Pantalla de Acceso Rápido (Login):** Permite el inicio de sesión institucional o demostración en 1 clic mediante credenciales preconfiguradas.
* **Dashboard Multitarea:** Pestañas dedicadas para búsqueda de trayectos, administración de viajes propios y seguimiento de solicitudes.
* **Rastreo GPS interactivo:** Visualización dinámica de la ubicación del conductor sobre el mapa con actualización periódica de coordenadas.
* **Soporte de Tema Oscuro/Claro:** Selector de tema integrado (`ThemePreferences`) en la barra de herramientas para personalizar la apariencia visual.

---

## 5. Estructura del Repositorio

```text
CarpoolingEstudiantilITQ/
├── apk/
│   └── app-debug.apk                   # Archivo ejecutable APK listo para instalación inmediata
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/carpoolingestudiantilitq/
│   │   │   │   ├── adapter/            # Adapters (ViajesAdapter, SolicitudesAdapter)
│   │   │   │   ├── model/              # Modelos (Usuario, Viaje, Solicitud)
│   │   │   │   ├── repository/         # Repositorios (AuthRepository, ViajesRepository)
│   │   │   │   ├── service/            # Servicios (NotificationHelper, MyFirebaseMessagingService)
│   │   │   │   ├── ui/                 # Vistas (LoginActivity, CrearViajeActivity, DetalleViajeActivity)
│   │   │   │   ├── util/               # Utilidades (ThemePreferences - Modo Oscuro/Claro)
│   │   │   │   ├── viewmodel/          # ViewModels (AuthViewModel, ConductorViewModel, PasajeroViewModel)
│   │   │   │   ├── App.java            # Clase Application e inicialización de canales de notificación
│   │   │   │   └── MainActivity.java   # Activity principal con menú de ajustes y tabs
│   │   │   ├── res/                    # Layouts XML, Drawables, Themes, Values (colors.xml, strings.xml)
│   │   │   └── AndroidManifest.xml    # Declaración de permisos, actividades y servicios FCM
│   │   ├── test/                       # Pruebas unitarias locales (JUnit 4)
│   │   │   ├── UserValidationTest.java # Pruebas de validación de correo institucional y roles
│   │   │   └── ViajesRepositoryTest.java # Pruebas de repositorios y LiveData
│   │   └── androidTest/                # Pruebas de interfaz automatizadas (Espresso)
│   │       └── LoginActivityTest.java  # Pruebas instrumentalizadas de UI para pantalla de Login
│   └── build.gradle.kts
├── build.gradle.kts
└── README.md                           # Documentación técnica oficial del proyecto
```

---

## 6. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
* **Android Studio:** Studio Ladybug / Jellyfish / 2026.2+
* **JDK:** Java Development Kit 17 (o JDK 11+).
* **Android SDK:** API 26+ (Android 8.0 Oreo o superior).

### Pasos para Ejecutar:
1. Clonar el repositorio público de GitHub:
   ```bash
   git clone https://github.com/tu-usuario/CarpoolingEstudiantilITQ.git
   ```
2. Abrir el proyecto en **Android Studio**.
3. Sincronizar dependencias de Gradle (`Sync Project with Gradle Files`).
4. (Opcional) Colocar el archivo `google-services.json` en el directorio `app/` para vincular tu proyecto propio de Firebase.
5. Seleccionar un emulador AVD (Android Virtual Device) o un dispositivo físico conectado con Depuración USB habilitada.
6. Ejecutar la aplicación pulsando el botón **Run 'app'** (`Shift + F10`).

---

## 7. Ejecución de Pruebas Automatizadas

Se cuenta con suites de pruebas automatizadas para verificar el correcto comportamiento de la aplicación tanto a nivel de lógica interna como de interfaz gráfica.

### 🧪 Pruebas Unitarias Locales (JUnit 4):
Ejecuta la validación de dominio institucional (`@queretaro.tecnm.mx`), creación de modelos de viaje y comportamiento del repositorio:
```bash
./gradlew test
```
*Archivos:* `UserValidationTest.java`, `ViajesRepositoryTest.java`

### 📱 Pruebas Instrumentalizadas de UI (Espresso):
Ejecuta pruebas de interfaz en emulador o dispositivo real para verificar visibilidad y cambio de pantallas:
```bash
./gradlew connectedDebugAndroidTest
```
*Archivos:* `LoginActivityTest.java`

---

## 8. Cuentas de Prueba (Demo Accounts)

Para facilitar la revisión por parte del docente, se incluyen botones de **Acceso Rápido Demo** en la pantalla de inicio de sesión. Alternativamente, se pueden utilizar las credenciales preconfiguradas:

### 🚘 Cuenta Conductor (Publicar Trayectos, Aprobar Solicitudes e Iniciar Viaje):
* **Correo Institucional:** `carlos.mendoza@queretaro.tecnm.mx`
* **Contraseña:** `123456`
* **Rol:** Conductor
* **Vehículo Configurado:** Nissan Versa Gris - Placas UKJ-88-12

### 🚌 Cuenta Pasajero (Buscar Trayectos, Reservar Asientos y Seguimiento GPS):
* **Correo Institucional:** `ana.torres@queretaro.tecnm.mx`
* **Contraseña:** `123456`
* **Rol:** Pasajero
