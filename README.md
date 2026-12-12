# Ruta Campus - Carpooling Estudiantil ITQ 🚗🎓

**Asignatura:** Tópicos Avanzados de Programación (SCD-1027)  
**Institución:** Instituto Tecnológico de Querétaro (TecNM Campus Querétaro)  
**Periodo:** Agosto - Diciembre 2026  
**PRD Seleccionado:** PRD 3 - Ruta Campus: Carpooling Estudiantil ITQ  

---

## 1. Título y Datos del Proyecto

* **Nombre de la Aplicación:** Ruta Campus - Carpooling Estudiantil ITQ
* **PRD:** Opción 3 (Ruta Campus)
* **Estudiante:** Comunidad Estudiantil ITQ
* **Carrera:** Ingeniería en Sistemas Computacionales / Electrónica
* **Docente:** Tópicos Avanzados de Programación (SCD-1027)
* **Fecha de Entrega:** Viernes 11 de Diciembre de 2026

---

## 2. Visión General y Roles de Usuario

**Ruta Campus** es una red móvil de movilidad compartida diseñada exclusivamente para la comunidad del Instituto Tecnológico de Querétaro (ITQ). Facilita la coordinación de traslados seguros, económicos y sustentables desde diversos puntos de la Zona Metropolitana de Querétaro hacia los campus de la institución (**ITQ Campus Centro** e **ITQ Campus Norte / Juriquilla**).

### Roles Implementados:
1. **Conductor (Estudiante/Docente con vehículo):**
   * Publica trayectos indicando punto de origen, hora de salida, campus destino y número de asientos libres.
   * Visualiza las solicitudes de reservación de asientos de otros estudiantes.
   * Aprueba o rechaza solicitudes en tiempo real.
   * Inicia el viaje ("En Camino"), transmite/simula coordenadas GPS en vivo y confirma la llegada al campus ("Completado").

2. **Pasajero (Estudiante/Docente):**
   * Consulta trayectos disponibles filtrados por disponibilidad y cercanía a los campus del ITQ.
   * Solicita lugar indicando su punto de abordaje sugerido.
   * Monitorea el estatus de su solicitud (Pendiente, Aceptada, Rechazada).
   * Rastrea la ubicación del vehículo en tiempo real sobre un mapa interactivo de Google Maps.

---

## 3. Matriz de Requisitos Técnicos

| Módulo / Requisito | Servicio / API Nativa | Descripción de Implementación |
| :--- | :--- | :--- |
| **Autenticación Segura** | Firebase Auth | Validación obligatoria de dominio de correo institucional (`@queretaro.tecnm.mx` / `@queretaro.tecnm.mx`). |
| **Persistencia NoSQL** | Cloud Firestore / Local Repo | Colecciones `usuarios`, `viajes` y `solicitudes` con sincronización en tiempo real y fallback local para AVD. |
| **Ubicación & Guiado GPS** | Google Maps SDK + Location API | Renderizado de ruta, marcadores vectoriales interactivos y transmisión/simulación de coordenadas en tiempo real. |
| **Notificaciones Instantáneas** | Firebase Cloud Messaging (FCM) | Alertas push e in-app prioritarias al confirmar asiento, cambio de estatus o llegada del conductor al campus. |
| **Arquitectura de Software** | Patrón MVVM en Java | Desacoplamiento estricto con `ViewModel`, `LiveData`, `Repository` y ViewBinding / Layouts XML. |

---

## 4. Estructura del Repositorio

```text
CarpoolingEstudiantilITQ/
├── apk/
│   └── app-debug.apk                   # Archivo ejecutable APK para instalación inmediata
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/carpoolingestudiantilitq/
│   │   │   │   ├── adapter/            # ViajesAdapter, SolicitudesAdapter
│   │   │   │   ├── model/              # Usuario, Viaje, Solicitud
│   │   │   │   ├── repository/         # AuthRepository, ViajesRepository
│   │   │   │   ├── service/            # NotificationHelper, MyFirebaseMessagingService
│   │   │   │   ├── ui/                 # LoginActivity, CrearViajeActivity, DetalleViajeActivity
│   │   │   │   ├── viewmodel/          # AuthViewModel, ConductorViewModel, PasajeroViewModel
│   │   │   │   └── MainActivity.java   # Dashboard con Tabs Conductor / Pasajero
│   │   │   ├── res/                    # Layouts XML, Drawables, Values, Strings
│   │   │   └── AndroidManifest.xml
│   │   ├── test/                       # Pruebas unitarias locales (JUnit 4)
│   │   └── androidTest/                # Pruebas de interfaz automatizadas (Espresso)
│   └── build.gradle.kts
├── build.gradle.kts
└── README.md                           # Documentación técnica oficial del proyecto
```

---

## 5. Instrucciones de Compilación y Ejecución

### Prerrequisitos:
* **Android Studio:** Jellyfish / Ladybug / 2026+
* **JDK:** Java Development Kit 11 o superior.
* **Android SDK:** API 26+ (Android 8.0 Oreo o superior).

### Pasos para Ejecutar:
1. Clonar este repositorio público de GitHub:
   ```bash
   git clone https://github.com/tu-usuario/CarpoolingEstudiantilITQ.git
   ```
2. Abrir el proyecto en **Android Studio**.
3. Sincronizar las dependencias de Gradle (`Sync Project with Gradle Files`).
4. Seleccionar un emulador AVD (Android Virtual Device) o conectar un dispositivo físico vía USB Debugging.
5. Presionar **Run 'app'** (`Shift + F10`).

---

## 6. Ejecución de Pruebas

### Pruebas Unitarias (JUnit 4):
Para ejecutar la suite de pruebas unitarias locales (validación de correo institucional, cálculo de asientos y lógica de repositorio):
```bash
./gradlew test
```

### Pruebas de Interfaz (Espresso):
Para ejecutar las pruebas automatizadas de UI en un emulador o dispositivo conectado:
```bash
./gradlew connectedDebugAndroidTest
```

---

## 7. Cuentas de Prueba (Demo Accounts)

Para facilitar la auditoría y evaluación rápida por parte del docente, se incluyen los botones de **Demostración Rápida** en la pantalla de inicio de sesión o se pueden utilizar las siguientes credenciales preconfiguradas:

### 🚘 Cuenta Conductor (Publicar Trayectos y Aprobar Asientos):
* **Correo Institucional:** `carlos.mendoza@queretaro.tecnm.mx`
* **Contraseña:** `123456`
* **Vehículo:** Nissan Versa Gris - Placas UKJ-88-12

### 🚌 Cuenta Pasajero (Buscar Rutas y Solicitar Asientos):
* **Correo Institucional:** `ana.torres@queretaro.tecnm.mx`
* **Contraseña:** `123456`
