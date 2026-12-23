# Navega360 para Android · Proyecto APK

Este paquete contiene **el proyecto fuente para compilar un APK Android**, no un APK ya compilado.

## Qué hace
- Abre el recorrido **público** publicado en Cloudflare Pages a pantalla completa.
- La primera vez solicita la URL HTTPS del recorrido y la recuerda en este teléfono.
- Mantiene el motor 360°, las escenas, los hotspots y los efectos definidos por el sitio publicado.
- Los enlaces externos (Facebook, Google Maps, etc.) se abren en la aplicación apropiada o el navegador del dispositivo.
- La música en bucle depende del recorrido y de las políticas de reproducción del dispositivo; el WebView se configura para permitirla sin gesto previo, cuando el sistema lo permita.
- Solo muestra el visor. **No incorpora el editor ni los archivos de gestión de Navega360**.

## Cómo obtener el APK gratis con GitHub Actions

1. Crea un repositorio NUEVO en GitHub, por ejemplo `navega360-apk-android` (no lo mezcles con el repositorio del sitio de Vercel/Cloudflare).
2. Descomprime este ZIP y sube **todos los archivos y carpetas de su interior** a la raíz del repositorio. El directorio `.github` debe quedar también subido (en Windows, habilita archivos ocultos).
3. En GitHub abre **Actions**. Si aparece la petición de habilitar workflows, confírmala.
4. En el menú izquierdo selecciona **Compilar APK Navega360** y pulsa **Run workflow** (rama `main`).
5. Cuando termine correctamente, abre la ejecución, baja a **Artifacts**, selecciona **Navega360-Teatro-APK** y descarga el ZIP.
6. Extrae `app-debug.apk` del ZIP descargado. Ese es el instalador Android de prueba.
7. En el teléfono Android abre el APK. Es posible que debas habilitar temporalmente la instalación desde esa fuente en Android.
8. En la primera ejecución pega la dirección **real** de Cloudflare Pages (HTTPS, `.pages.dev` o dominio propio), por ejemplo `https://TUSITIO.pages.dev/`, y toca **Guardar y abrir**.

El APK de depuración queda firmado automáticamente con una clave de prueba para instalación manual; no es una versión de producción firmada para Google Play.

## Compilar con Android Studio

1. Instala Android Studio y abre la carpeta de este proyecto.
2. Acepta la sincronización de Gradle y permite que instale los componentes Android SDK necesarios.
3. Ejecuta **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
4. El archivo aparece en `app/build/outputs/apk/debug/app-debug.apk`.

## Preguntas frecuentes

**¿Funciona sin internet?** No: las fotografías siguen alojadas en Cloudflare Pages. La caché puede ayudar, pero no garantiza funcionamiento sin conexión.

**¿Dónde se cambia la URL?** Abre la app y pulsa el ícono de configuración `⚙` en la esquina superior derecha. La URL se guarda solamente en ese teléfono.

**¿Puede un visitante modificar el recorrido?** No desde esta app: abre el visor público, sin herramientas de edición. Es importante que el sitio de Cloudflare corresponda al ZIP del **recorrido** y no al ZIP del editor.

**¿Tiene costo de suscripción?** No hay servicios de pago añadidos: el código usa WebView de Android y el alojamiento que ya configuraste en Cloudflare Pages. GitHub Actions puede estar sujeto a la cuota de tu cuenta (repositorios públicos pueden tener reglas distintas).

**¿Por qué no incluye las fotos en el APK?** Mantiene el instalador pequeño y permite actualizar las imágenes desde Cloudflare sin generar otro APK. Una edición completamente sin conexión necesita una compilación diferente que empaquete los archivos y adapte sus rutas.

**¿Está compilado y probado en un celular?** No; el proyecto se creó sin SDK Android disponible en el entorno de origen. Debe compilarse y comprobarse con Android Studio o GitHub Actions.

## Archivos clave

- `app/src/main/java/mx/navega360/teatro/MainActivity.java` — interfaz, WebView y enlaces externos.
- `app/src/main/AndroidManifest.xml` — permisos y pantalla principal.
- `app/build.gradle` — configuración de Android.
- `.github/workflows/compilar-apk.yml` — compilación automática.
