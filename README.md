# SiMONROOMS 🏫📱

**SiMONROOMS** es una aplicación móvil nativa para Android diseñada para la gestión, reserva y administración inteligente de espacios académicos (salones de estudio y laboratorios) en entornos universitarios.

---

## 🚀 Características Principales

### 👨‍🎓 Para Estudiantes y Profesores
- **Búsqueda y Filtrado Avanzado**: Explora salones por sede, capacidad, disponibilidad de computadores y horarios.
- **Reserva Intuitiva y Flexible**: Selecciona fecha y turno horario (con estado de disponibilidad *Libre* u *Ocupado* en tiempo real).
- **Gestión de Reservas**: Visualiza reservas activas e historial; modifica la fecha u hora o cancela tu reserva en cualquier momento.
- **Códigos QR y Enlaces Profundos (*Deep Links*)**: Comparte cualquier salón mediante un código QR único o un enlace nativo (`simonrooms://room/{id}`).
- **Notificaciones Push Nativas**: Avisos en la barra de estado y pantalla de bloqueo antes de cada reserva.
- **Internacionalización Completa (Multiidioma)**: Soporte completo para 5 idiomas:
  - 🇪🇸 Español
  - 🇺🇸 Inglés
  - 🇵🇹 Portugués
  - 🇯🇵 Japonés (`日本語`)
  - 🇨🇳 Chino (`中文`)

### 🛡️ Para Moderadores y Administradores
- **Control de Acceso por Rol**: Registro exclusivo de moderadores protegido mediante código secreto institucional.
- **Gestión de Salones y Avisos**: Creación de nuevos salones de estudio y publicación de anuncios oficiales.
- **Ventanas Emergentes Inteligentes (*Pop-ups*)**:
  - Control de frecuencia con **temporizador de 2 horas** desde el descarte para no saturar al usuario.
  - Notificación push automática enviada al celular de los usuarios al publicar un anuncio.

---

## 🛠️ Tecnologías y Arquitectura

- **Lenguaje**: [Kotlin](https://kotlinlang.org/)
- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) con **Material Design 3**
- **Arquitectura**: MVVM (Model-View-ViewModel) + Unidirectional Data Flow
- **Base de Datos & Auth**: [Firebase Cloud Firestore](https://firebase.google.com/docs/firestore) y [Firebase Authentication](https://firebase.google.com/docs/auth)
- **Generación de Códigos QR**: [ZXing Core](https://github.com/zxing/zxing)
- **Carga de Imágenes**: [Coil Compose](https://coil-kt.github.io/coil/compose/)
- **Notificaciones**: Android NotificationManager & NotificationCompat API (Canales de Alta Prioridad)

---

## 📦 Configuración e Instalación

### 1. Requisitos Previos
- Android Studio Ladybug o superior.
- JDK 11 o superior.
- Dispositivo Android con Android 12 (API 31) o superior.

### 2. Configurar Firebase (`google-services.json`)
Por razones de seguridad, las credenciales privadas de Firebase no están incluidas en este repositorio público.
1. Crea un proyecto en la [Consola de Firebase](https://console.firebase.google.com/).
2. Registra una aplicación Android con el nombre de paquete `com.example.simonrooms`.
3. Descarga el archivo `google-services.json` e inclúyelo en la carpeta `/app` de tu proyecto local (puedes tomar de referencia el archivo `app/google-services.json.example`).
4. Habilita **Firebase Authentication** (Email/Password) y **Cloud Firestore**.

### 3. Compilación
Abre el proyecto en Android Studio y ejecuta:
```bash
./gradlew assembleDebug
```

---

## 📄 Licencia y Créditos
Proyecto desarrollado para la gestión eficiente de espacios académicos. Todos los derechos reservados.
