# Revisiones del guion antes de cada corrida

Regla: antes de gastar una corrida, el guion y la prueba se pasan por DeepSeek en el navegador
(solo el código: sin datos personales, sin tokens, sin rutas con el nombre del dueño) y se
anota aquí qué observaciones eran reales y cómo quedaron.

## 16 dic 2026 - molde pequeño (abrir y ida y vuelta)

Seis observaciones. Cuatro reales, ya corregidas. Dos no eran problema.

1. REAL. `APK_PATH` se usaba en el paso "Comprobar el APK por dentro", antes del paso que la define.
   Corregido: ese paso usa su propia variable local `APKFILE`.
2. REAL. Las precondiciones estaban antes de descomprimir pero comprobaban `gradlew` y
   `gradle.properties`, que solo existen después de descomprimir.
   Corregido: partido en dos pasos, el zip antes de descomprimir y el resto después.
3. REAL. `gh release create` fallaba al repetir la misma corrida porque la etiqueta ya existía.
   Corregido: `gh release delete --tag --yes` antes de crearla.
4. REAL. La prueba buscaba "Prueba Musica" por coincidencia parcial y también encajaba con
   "Prueba Musica Dos"; además `dumpWindowHierarchy` podía leerse antes de estar escrito.
   Corregido: coincidencia exacta con `By.text`, y espera con reintentos hasta que el XML tenga contenido.
5. NO ERA PROBLEMA. El nombre de la tarea `connectedFossDebugAndroidTest`: ya había corrido en la #11.
6. NO ERA PROBLEMA. El formato de la huella de firma: comparado contra la salida real de la #10
   (minúsculas, sin dos puntos).
