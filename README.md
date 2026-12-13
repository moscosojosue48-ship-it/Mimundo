# Mimundo

Aplicación Android nativa de chat de roleplay con IA. Personal, sin suscripciones, cuentas ni servidores propios.

## Stack técnico
- Kotlin 1.9.24 · AGP 8.5.2 · compileSdk 34 · minSdk 26
- Jetpack Compose · Room 2.6.1 · OkHttp · Kotlinx Serialization

## Estado del proyecto
| Módulo | Descripción | Estado |
|---|---|---|
| 1.1 | Room v2: FKs, índices y migración 1→2 | Mergeado |
| 1.5 | Firma release, backup rules y CI endurecido | En rama; CI Debug verde, pendientes keystore y secretos |
| 1.2 | SAF + export/import con validación | En rama, pendiente CI |
| 2 | ApiManager multi-proveedor + Keystore | Pendiente |
| 3 | CRUD mundos/personajes/historias | Pendiente |
| 4 | Chat de roleplay con historial | Pendiente |
| 5 | Pulido UI y navegación ampliada | Pendiente |
| 6 | R8, tests CI completos y publicación | Pendiente |

## Compilar
    gradle assembleDebug

## Tests instrumentados
Requiere emulador o dispositivo conectado:
    gradle connectedDebugAndroidTest

## Seguridad
- Las exportaciones incluyen solo mundos, personajes, historias y mensajes.
- No se exportan claves API, tokens ni preferencias del proveedor.
- Android Auto Backup excluye SharedPreferences mediante las reglas del proyecto.
- Nunca subir archivos JKS, propiedades de keystore ni credenciales al repositorio.

## Licencia
Proyecto personal. Sin licencia pública.
