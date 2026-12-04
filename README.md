# Galería de fotos (Jetpack Compose + Spring Boot)

App Android que muestra las **fotos reales del teléfono**, pide el permiso de lectura y permite **compartir** y **eliminar** los archivos. Un backend propio en Spring Boot guarda lo que el teléfono no guarda: pie de foto, ubicación, favoritos, marcadores, contactos frecuentes y el registro de lo que se comparte.

```
Galeria/
├── galeria-backend/   → Backend REST (Spring Boot, Java 21), puerto 8091
├── GaleriaApp/        → App Android (Kotlin + Jetpack Compose)
├── fotos_prueba/      → 20 imágenes ilustradas para cargar en el emulador
└── generar_fotos.py   → Script que generó esas imágenes
```

## 1. Ejecutar el backend

```powershell
cd "Galeria\galeria-backend"
.\gradlew.bat bootRun
```

Queda en **http://localhost:8091** (el 8080 lo ocupa Docker y el 8090 el backend del parcial).

| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/photos` | Toda la información extra guardada |
| GET | `/photos/{id}` | Información de una foto (vacía si aún no tiene) |
| PUT | `/photos/{id}` | Guarda pie de foto y ubicación (400 si no son válidos) |
| PUT | `/photos/{id}/favorite` | `{"favorito": true}` |
| PUT | `/photos/{id}/bookmark` | `{"marcador": true}` |
| DELETE | `/photos/{id}` | Borra la información de una foto eliminada del teléfono (204) |
| GET | `/contacts` | Contactos frecuentes ficticios para la hoja de compartir |
| POST | `/shares` | `{"fotoId": 31, "destino": "Laura Pérez"}` → registra el envío (201) |

`{id}` es el **id de la foto en MediaStore** (la base de datos de fotos de Android), así el backend sabe a qué archivo del teléfono pertenece cada dato. Todo vive en memoria.

## 2. Ejecutar la app

1. Abrir `GaleriaApp` en Android Studio y encender el backend.
2. Ejecutar en el emulador (probado en Pixel 8, API 37).
3. **Poner fotos en la galería del emulador** (si está vacía):

```powershell
adb push "Galeria\fotos_prueba\." /sdcard/Pictures/Galeria/
```

```powershell
adb shell content call --method scan_volume --uri content://media --arg external_primary
```

   También sirve abrir la cámara del emulador y tomar fotos.

## 3. Permisos (lo nuevo frente a MySuperApp)

| Acción | Cómo se pide | Archivo |
|---|---|---|
| Ver las fotos | Permiso en tiempo de ejecución: `READ_MEDIA_IMAGES` (Android 13+), `READ_EXTERNAL_STORAGE` (Android 12 o menos). En Android 14+ el usuario puede dar acceso **parcial** (`READ_MEDIA_VISUAL_USER_SELECTED`): la app lo detecta y muestra "Elegir más". | `AndroidManifest.xml`, `ui/permisos/PermisosGaleria.kt`, `FotosScreen.kt` |
| Permiso negado para siempre | Si el usuario marca "no volver a preguntar", la app muestra **Abrir ajustes**. Al volver, `MainActivity.onResume()` revisa de nuevo el permiso. | `FotosScreen.kt`, `MainActivity.kt` |
| Eliminar | Android no deja borrar fotos ajenas sin autorización: en Android 11+ se usa `MediaStore.createDeleteRequest`, que abre el **diálogo del sistema** ("¿Permitir que Galería mueva esta foto a la papelera / la elimine?"). En Android 10 se captura `RecoverableSecurityException`. En Android 8–9 basta `WRITE_EXTERNAL_STORAGE`. Solo si el usuario acepta se quita de la lista y se borra su info en el backend. | `data/local/MediaStoreDataSource.kt`, `GaleriaViewModel.eliminar()` y `confirmarEliminacion()` |
| Compartir | `Intent.ACTION_SEND` / `ACTION_SEND_MULTIPLE` con `FLAG_GRANT_READ_URI_PERMISSION`: la app elegida (WhatsApp, correo, Bluetooth…) recibe permiso **temporal** para leer solo esas fotos. | `ui/components/CompartirSistema.kt` |

## 4. Arquitectura (igual a MySuperApp)

```
ui (screens, components, state, permisos) → viewModel → domain (usecase, model, repository)
                                                         ↑
        data (local/MediaStore + remote/Retrofit, mapper, repository impl) ← di (Hilt)
```

- `GaleriaDispositivoRepository` → fotos del teléfono (MediaStore).
- `FotoInfoRepository` → información extra en el backend (Retrofit).
- `CompartirRepository` → contactos y registro de compartidos (Retrofit).
- `GaleriaViewModel` une las dos fuentes: si el backend está apagado **las fotos se siguen viendo** y aparece un aviso con "Reintentar".

## 5. Pantallas

| Pantalla | Qué hace |
|---|---|
| Fotos | Cuadrícula de 4 columnas, total de elementos, fecha más reciente, búsqueda (nombre, álbum, descripción, ubicación) y modo **Seleccionar** para compartir o eliminar varias |
| Detalle | Foto completa, tira de miniaturas, barra con compartir, favorito, editar, info y eliminar |
| Info (panel del detalle) | Pie de foto, fecha y hora, álbum, nombre de archivo, MP, resolución, tamaño y ubicación |
| Compartir | Contactos (GET /contacts) → **Listo** registra el envío (POST /shares) y abre el menú de compartir de Android; "Más aplicaciones…", marcador, favoritos |
| Editar | Formulario con validación (máx. 150 / 60 caracteres, sin direcciones exactas ni teléfonos) → PUT /photos/{id} |

## 6. Ajustes técnicos que conviene saber explicar

- **`targetSdk = 36`**: en API 37 Android también exige un permiso de red local para hablar con `10.0.2.2`.
- **`network_security_config.xml`**: permite HTTP solo hacia el backend local.
- **Carga de imágenes sin librerías externas** (`ImagenGaleria.kt`): `loadThumbnail` para miniaturas, `ImageDecoder` reducido para la foto grande, en `Dispatchers.IO`, con una `LruCache` en memoria.
