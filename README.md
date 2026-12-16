# TPV Hostelería Pro — Fase 1: Autenticación, Persistencia y Gestión de Usuarios

Aplicación de escritorio desarrollada en **Java (Swing)** con **Maven** para la gestión de personal y acceso a un Terminal Punto de Venta (TPV) orientado a bares y restaurantes.

Esta primera fase implementa la identidad visual base, la conexión persistente con **Cloud Firestore**, la autenticación segura mediante **Firebase Authentication** (correo/contraseña y Google OAuth 2.0) y el control de acceso basado en roles (`ADMIN`, `CAMARERO`, `COCINERO`).

---

## Tecnologías utilizadas

* **Lenguaje y UI:** Java 11+ y Java Swing.
* **Gestión de dependencias:** Apache Maven.
* **Autenticación:** Firebase Authentication REST API (Email/Password y Google OAuth 2.0) + Firebase Admin SDK.
* **Base de datos:** Cloud Firestore (colección `usuarios` normalizada por `uid`).
* **Serialización JSON:** Google Gson.

---

## Funcionalidades implementadas

### Módulo de Usuario y Roles
* **Registro completo:** Alta de empleados recogiendo datos operativos del TPV (`nombre`, `apellidos`, `email`, `telefono`, `rol`, `turno` y `zonaAsignada`) con validación estricta de campos vacíos, formato de correo, teléfono, longitud de contraseña y control de duplicados.
* **Inicio de sesión:** Acceso mediante correo/contraseña y mediante cuenta de Google.
* **Control de sesión y bienvenida personalizada:** Pantalla principal con banner, icono, saludo con el nombre real del empleado y botones adaptados a su rol.
* **Gestión de perfil:** Edición persistente de los datos del empleado (con refresco inmediato en la interfaz) y cambio de contraseña gestionado por Firebase Auth.

### Módulo de Administración (`ADMIN`)
* **Vista exclusiva:** Control de acceso validado tanto en la interfaz como en la lógica interna del panel.
* **Listado actualizado:** Tabla con todos los empleados registrados en Firestore, sus datos y roles.
* **Eliminación segura:** Borrado persistente en Firestore y Firebase Authentication con diálogo de confirmación previa y **bloqueo de autoborrado** para impedir que el administrador elimine su propia cuenta activa.

---

## Arquitectura del proyecto

```text
src/main/java/com/tpv/
├── TPVRestaurante.java         # Punto de entrada de la aplicación
├── config/
│   ├── ConfigLoader.java       # Carga externa de claves desde config.properties
│   └── FirebaseInitializer.java# Inicialización de Firebase Admin SDK y Firestore
├── model/
│   └── Usuario.java            # Modelo de datos del empleado
├── service/
│   ├── AuthService.java        # Registro, login (email y Google) y traducción de errores
│   └── UsuarioService.java     # CRUD en Firestore, cambio de contraseña y borrado seguro
├── util/
│   ├── EstilosTPV.java         # Paleta de colores, icono e imagen de bienvenida
│   ├── SessionManager.java     # Control de sesión activa y verificación de rol
│   └── Validador.java          # Validaciones de formularios y expresiones regulares
└── ui/
    ├── LoginFrame.java         # Pantalla de inicio de sesión
    ├── RegistroFrame.java      # Pantalla de alta de empleados
    ├── BienvenidaFrame.java    # Panel principal personalizado por rol
    ├── PerfilDialog.java       # Edición de perfil y contraseña
    └── AdminFrame.java         # Panel exclusivo de administración
```

---

## Configuración y ejecución local

Por seguridad, las credenciales privadas están excluidas del repositorio mediante `.gitignore`. Para ejecutar el proyecto en local:

1. Clona el repositorio:
   ```bash
   git clone https://github.com/TU_USUARIO_COLEGIO/TPVRestaurante.git
   cd TPVRestaurante
   ```
2. Copia `config.properties.example` en la raíz del proyecto, renómbralo a `config.properties` y rellena tus claves de Firebase y Google OAuth:
   ```properties
   FIREBASE_API_KEY=tu_api_key_de_firebase
   GOOGLE_CLIENT_ID=tu_client_id_de_google
   GOOGLE_CLIENT_SECRET=tu_client_secret_de_google
   FIREBASE_SERVICE_ACCOUNT_PATH=serviceAccountKey.json
   ```
3. Coloca el archivo de clave privada de tu cuenta de servicio de Firebase (`serviceAccountKey.json`) en la raíz del proyecto (junto a `pom.xml`).
4. Compila y ejecuta el proyecto desde NetBeans (`Build with Dependencies` y luego `Run` / `F6`) o mediante Maven:
   ```bash
   mvn clean compile exec:java -Dexec.mainClass="com.tpv.TPVRestaurante"
   ```
