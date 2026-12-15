# BUBU – prototipo Android

Primera versión de BUBU: un Frenchie flotante que aparece tras un intervalo aleatorio. Al tocarlo, se aplasta, reproduce un sonido original y desaparece.

## Qué incluye
- Ventana flotante Android (`SYSTEM_ALERT_WINDOW`).
- Servicio en primer plano iniciado por el usuario.
- Apariciones aleatorias cada 20–55 segundos.
- Animación squish y efecto de sonido.
- Botón para activar y detener desde la app.

## Importante
Este es un prototipo inicial. Android exige que el usuario autorice «Mostrar sobre otras aplicaciones». El servicio muestra una notificación persistente mientras BUBU está activo. El comportamiento en segundo plano y la autorización pueden variar según la marca y versión de Android. No se oculta sobre pantallas sensibles del sistema.

## Cómo obtener el APK usando solo el teléfono
1. En el navegador Android abre GitHub y crea una cuenta si no tienes.
2. Crea un repositorio nuevo llamado `BUBU-Android`.
3. Sube el contenido de este ZIP (descomprímelo primero con Archivos).
4. Abre la pestaña **Actions** del repositorio.
5. Espera a que termine **Build BUBU APK**.
6. En la ejecución terminada, abre **Artifacts** y descarga `BUBU-debug-apk`.
7. Descomprime el artefacto y toca `app-debug.apk` para instalarlo. Android puede pedir permiso para instalar desde ese navegador/gestor de archivos.

## Limitaciones de esta primera versión
- El arte del personaje es un recorte de la ilustración conceptual inicial; se reemplazará por sprites/poses transparentes más pulidos.
- El sonido es un efecto sintético original, no una grabación de voz.
- Es una compilación de prueba (debug), no una versión lista para Google Play.
