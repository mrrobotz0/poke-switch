# Poké Switch — proyecto Android inicial

## Qué incluye
- Interfaz Android moderna en Jetpack Compose.
- Alta y borrado de cuentas, favoritos, búsqueda y filtros por proveedor.
- Guarda únicamente nombre, proveedor e indicador de favorito en preferencias locales.
- Botón para abrir Pokémon GO si está instalado.

## Importante
Esta primera versión NO cambia automáticamente la sesión de Pokémon GO. Android y Pokémon GO no ofrecen una vía pública y segura para que una app externa cambie la cuenta iniciada. El inicio de sesión debe completarse dentro de Pokémon GO mediante sus opciones oficiales.

No se almacenan correos, contraseñas, códigos de verificación ni tokens.

## Cómo compilar en Android Studio
1. Instala Android Studio en un ordenador.
2. Descomprime este proyecto.
3. Abre la carpeta `PokeSwitch` desde Android Studio.
4. Acepta la sincronización de Gradle e instala Android SDK 35 si lo solicita.
5. Conecta tu Xiaomi con depuración USB activada o usa un emulador.
6. Ejecuta con Run, o usa Build > Build APK(s) para generar el APK.

## Datos técnicos
- Paquete: `com.pokeswitch.app`
- Min Android: Android 8.0 (API 26)
- Kotlin + Jetpack Compose
- Gradle Android plugin 8.7.3

Este es un proyecto fuente inicial, no un APK ya compilado. Para compilarlo necesitas Android Studio y el SDK de Android.
