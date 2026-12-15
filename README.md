# Mensajes KDF LuX

Aplicación Android nativa Kotlin/Jetpack Compose para mensajería y gestión de mensajes. El código incluye interfaz principal, receptor SMS, contactos, notificaciones y permisos de mensajería.

## Requisitos
- Android Studio y JDK 17.
- Android SDK Platform 36 / Build Tools 36.
- Android 7.0 (API 24) o superior.
- Teléfono físico con SIM para pruebas reales de SMS/MMS.

## Compilación
No se encontró `gradlew` ni `gradle-wrapper.jar`, aunque sí existe `gradle-wrapper.properties`. Regenera el wrapper desde Android Studio o usa Gradle instalado:
```bash
gradle clean assembleDebug
gradle test
gradle lint
``
APK Debug: `app/build/outputs/apk/debug/app-debug.apk`.

## Permisos y distribución
El manifiesto declara permisos de SMS/MMS, contactos, audio y notificaciones. Los permisos SMS y el rol de aplicación SMS predeterminada están sujetos a restricciones de Android y políticas de distribución. Solicita cada permiso en contexto y prueba recepción/envío en dispositivo; declarar un permiso no garantiza que el sistema lo conceda.

## Firma
La variante Release usa un keystore configurado por variables de entorno. Mantén el keystore y sus contraseñas fuera del repositorio y conserva la misma clave para futuras actualizaciones.

## Pruebas
Comprueba recepción SMS, notificaciones, contactos, manejo de permisos y comportamiento sin SIM. Las funciones de red móvil dependen del operador.
