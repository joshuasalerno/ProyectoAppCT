

## Requisitos previos

| Herramienta | Versión mínima |
|---|---|
| Android Studio | Hedgehog (2023.1) o superior |
| JDK | 17 |
| Android SDK | API 26+ (minSdk) / API 34 (targetSdk) |
| Gradle | 8.4 (descargado automáticamente) |

---


## Usuarios de prueba (creados automáticamente)

Al arrancar la app por primera vez se insertan automáticamente en la base de datos SQLite local:

| Usuario | Contraseña |
|---|---|
| 1001 | 1234 |
| 1002 | 1234 |
| 1003 | 1234 |
| 1004 | 1234 |
| 1005 | 1234 |

No es necesario registrarse; usa cualquiera de estas credenciales.

---


## Notas para producción

Todos los archivos en `database/` contienen el comentario:

```java
// DATABASE LAYER
// TODO: Sustituir SQLite por API REST o backend en producción.
```

Para migrar a un backend real basta con reimplementar los métodos de `UserRepository` y `ReservationRepository` apuntando a una API REST — **las Activities y la UI no requieren ningún cambio**.
