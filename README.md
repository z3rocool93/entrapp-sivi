# EntrApp - SIVi

Aplicación móvil Android para el registro rápido de ingreso y asistencia de participantes a eventos activos del sistema **SIVi**.

## Funcionalidades

- **Selección de evento activo (`MainActivity`)**: consulta automáticamente los eventos disponibles desde la API y permite elegir el evento al cual se registrarán los asistentes.
- **Registro de asistentes (`Ingreso`)**:
  - Selección rápida de **procedencia** mediante botones diferenciados por color (*Funcionario*, *Estudiante*, *Académico*, *Alumni (Titulado)*, *Empleador*, *Público General*).
  - Ingreso de **nombre completo** (obligatorio), **correo electrónico** (opcional, con validación de formato) y **edad** (opcional).
  - Soporte integrado para formateo y validación de **RUT** chileno (campo actualmente oculto en el formulario).
  - Registro de fecha y hora local en formato `yyyy-MM-dd HH:mm:ss` con confirmación visual mediante `Snackbar`.

## Stack tecnológico

- **Lenguaje**: Java (`JavaVersion.VERSION_11`)
- **UI**: AndroidX (`AppCompat`, `ConstraintLayout`, `Activity` Edge-to-Edge), Material Components, [FlexboxLayout](https://github.com/google/flexbox-layout)
- **Red / API**: [Retrofit 2](https://square.github.io/retrofit/) + Gson (`converter-gson`)
- **Build**: Gradle `8.14.6` · Android Gradle Plugin `8.13.1`
- **Compatibilidad Android**: `minSdk 24` (Android 7.0) · `compileSdk 36` · `targetSdk 36`

## Endpoints de la API

Base URL configurada en `ApiClient.java`: `https://boleteria.indecsur.cl/`

| Método | Endpoint | Descripción |
| --- | --- | --- |
| `GET` | `api-v2/obtener-eventos-activos-lista` | Obtiene el listado de eventos activos (`id_evento`, `nombre`). |
| `POST` | `api-v2/registrar` | Registra el ingreso de un asistente (`id_evento`, `fecha`, `procedencia`, `nombre`, `correo`, `rut`, `telefono`, `edad`). |

## Estructura del proyecto

```text
app/src/main/
├── AndroidManifest.xml
├── java/com/example/siviprojectv3/
│   ├── MainActivity.java            # Selección de evento activo
│   ├── Ingreso.java                 # Formulario de registro de ingreso
│   ├── api/
│   │   ├── ApiClient.java           # Configuración de Retrofit
│   │   └── ApiService.java          # Definición de endpoints REST
│   └── models/
│       ├── EventoListItem.java
│       ├── EventosListaResponse.java
│       ├── EventoResponse.java
│       ├── IngresoRequest.java
│       └── IngresoResponse.java
└── res/
    ├── drawable/                    # Fondos y estilos de botones/spinner
    ├── layout/                      # activity_main.xml, activity_ingreso.xml, custom_spinner_item.xml
    ├── mipmap-*/                    # Íconos y logotipos de la aplicación
    └── values/                      # Colores, textos y temas
```

## Requisitos y configuración local

1. **Clonar el repositorio**:
   ```bash
   git clone https://github.com/z3rocool93/entrapp-sivi.git
   ```
2. **Abrir en Android Studio**.
3. **Verificar el Gradle JDK (importante)**:
   - Gradle `8.14.6` es compatible con **Java 8 a 24** (se recomienda **JDK 21**).
   - Si Android Studio usa un JBR con Java 25+, cambia el JDK en:  
     `Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK → JDK 21`.
4. **Sincronizar y ejecutar**:
   - Ejecuta **Sync Project with Gradle Files** y corre la app en un emulador o dispositivo físico con Android 7.0 (API 24) o superior.

## Permisos

- `android.permission.INTERNET`: requerido para consultar eventos activos y enviar registros a la API.
