# Estado del proyecto Musica

App de musica de Toby: fork personal de Fossify Music Player, con diseno tipo Apple Music.
Repo: https://github.com/toby-builds/musica-oficial (publico). Paquete que usa Toby:
`org.fossify.musicplayer.debug` (variante debug del sabor `foss`).

## Regla de Android que hay que tener siempre presente

Android no deja instalar un APK con `versionCode` menor que el que ya esta puesto:

> "The Android system uses the versionCode value to protect against downgrades by preventing
> users from installing an APK with a lower versionCode than the version currently installed
> on their device." (developer.android.com/studio/publish/versioning)

Consecuencia: **si algun dia hay que devolverle la app a como estaba, NO basta con bajar el
APK viejo del repositorio**. Hay que compilar el codigo de esa version con un `versionCode`
mayor que el instalado y con la misma llave de firma, y darselo para que lo instale encima.
La unica forma de forzar uno menor es `adb install -d` desde un computador con depuracion USB,
y eso no es lo que queremos.

## Versiones

| versionName | versionCode | Que trae | Firma |
| --- | --- | --- | --- |
| 1.8.6 | 30 | app original de Fossify | llave vieja F8C6F575... (perdida al desinstalar) |
| 1.9.0 | 31 | correccion de contraste en Escuchar, pantalla de letra | llave nueva 8F8E2B8B... |
| 2.0.0 | 32 | rediseno Apple Music (Escuchar, Biblioteca, Novedades, Buscar, mini reproductor) | llave nueva 8F8E2B8B... |
| 2.0.1 | 33 | letra: sin tiempos no hay toque muerto, aviso en pantalla, alpha legible | llave nueva 8F8E2B8B... |

Certificado SHA-256 de la llave nueva:
`8F:8E:2B:8B:EE:69:87:04:6C:A6:98:60:22:6E:31:EE:6E:C7:5F:02:17:FE:41:A3:56:98:CE:CB:12:E3:A5:BA`

La llave esta en R2 (`boveda-respaldo/llaves-del-sistema/musica.p12`), en los secretos del repo
(`KEYSTORE_B64`, `KEYSTORE_PASS`, `KEY_ALIAS`) y la contrasena en la boveda de Instinct.

## Base de datos

`SongsDatabase` version 16, identica entre 1.9.0 y 2.0.0 (mismas entidades, cero diferencias).
Una version vieja abre la base de una nueva sin migrar nada, asi que volver atras con un
`versionCode` mayor no toca listas, cola, ajustes ni letras guardadas.

## Como se compila y se entrega

- Solo en GitHub Actions, nunca en local. Workflow: "Arreglo de contraste en Escuchar"
  (`.github/workflows/arreglo.yml`, manual). Compila `:app:assembleFossDebug` con la firma fija,
  pasa la prueba en emulador en claro y oscuro, y publica:
  - el APK en la rama `apk`
  - las capturas y los registros en la rama `capturas`
- Los APK que se le pasan a Toby se sirven desde R2 por el worker:
  `https://recordatorios-api.cesarronier.workers.dev/apk/musica-<version>.apk`
  (bucket `boveda-respaldo`, prefijo `apk/`). Subir un APK ahi necesita credencial de R2.
- Antes de entregar: mirar las capturas del emulador. Nada se le manda a Toby sin verlas.

## Decisiones de Toby

- Una sola app: se trabaja sobre su paquete (`org.fossify.musicplayer.debug`). Nada de paquetes
  aparte tipo `.prueba`.
- El diseno se calca del patron medido de Apple Music (ver `patron-apple-music.md`), no a ojo.
- Nada de entregas a medias: cuando este todo, se entrega.

## Pendiente del rediseno

- Novedades: solo tiene el color y la tipografia, falta la maqueta.
- Reproductor a pantalla completa: solo cambio la tipografia; falta el diseno de Apple Music.
- Resto de pantallas y detalles que vayan saliendo.

## Historial corto

- 1.9.0: se le pidio desinstalar e instalar limpio porque cambiaba la llave de firma.
- 2.0.0: se instalo encima de la 1.9.0 (misma llave), conservando datos.
- 2.0.1: arreglo de la letra sin tiempos. En curso.
