#!/usr/bin/env bash
# Corre dentro del emulador ya encendido: instala la app, la prueba en modo claro y en
# modo oscuro, y saca las dos capturas de Escuchar.
set -uo pipefail

PAQUETE="org.fossify.musicplayer.debug"

sudo apt-get update -qq
sudo apt-get install -y -qq ffmpeg fonts-dejavu-core python3-pil

# Musica de prueba: dos carpetas con nombre real y una con identificador.
python3 - <<'PY'
import os, subprocess
salida = '/tmp/musica-prueba'
os.makedirs(salida, exist_ok=True)
fuente = '/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
pistas = [('Noche de Neon', 'Aurora Valle', 'Himnos', '1E3A8A'),
          ('Marea Alta', 'Camila Ruiz', 'Baladas', '0F766E'),
          ('Fuego Lento', '', '3d3148c8-503d-4892-a6c8-d6b4f1bbab68', '9F1239')]
for i, (titulo, artista, carpeta, color) in enumerate(pistas, start=1):
    portada = f'{salida}/c{i}.png'
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'lavfi', '-i', f'color=c=0x{color}:s=500x500',
                    '-frames:v', '1', '-vf',
                    f"drawtext=fontfile={fuente}:text='{carpeta[:12]}':fontcolor=white:fontsize=44:x=(w-text_w)/2:y=(h-text_h)/2",
                    portada], check=True)
    tono = f'{salida}/t{i}.mp3'
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-f', 'lavfi', '-i', f'sine=frequency={240+i*40}:duration=45',
                    '-c:a', 'libmp3lame', '-b:a', '128k', tono], check=True)
    destino = os.path.join(salida, carpeta)
    os.makedirs(destino, exist_ok=True)
    etiquetas = ['-metadata', f'title={titulo}']
    if artista:
        etiquetas += ['-metadata', f'artist={artista}']
    subprocess.run(['ffmpeg', '-y', '-loglevel', 'error', '-i', tono, '-i', portada, '-map', '0:a', '-map', '1:v',
                    '-c:a', 'copy', '-c:v', 'mjpeg', '-id3v2_version', '3'] + etiquetas +
                   ['-metadata:s:v', 'title=Album cover', '-metadata:s:v', 'comment=Cover (front)',
                    os.path.join(destino, f'pista{i}.mp3')], check=True)
print('musica lista')
PY

adb shell mkdir -p /sdcard/Music
for f in $(find /tmp/musica-prueba -name 'pista*.mp3'); do
  carpeta=$(basename "$(dirname "$f")")
  adb shell mkdir -p "/sdcard/Music/$carpeta"
  adb push "$f" "/sdcard/Music/$carpeta/" >/dev/null
done
adb shell find /sdcard/Music -name '*.mp3'

chmod +x gradlew

correr_prueba() {
  local modo="$1"
  ./gradlew --no-daemon :app:connectedFossDebugAndroidTest \
    -Pandroid.testInstrumentationRunnerArguments.class=org.fossify.musicplayer.EscucharCapturaTest > "/tmp/prueba-$modo.log" 2>&1
  local estado=$?
  echo "salida de la prueba ($modo): $estado"
  tail -40 "/tmp/prueba-$modo.log"
  echo "--- resultados de la prueba ($modo)"
  find app/build/outputs/androidTest-results -name '*.xml' -print -exec cat {} \; 2>/dev/null | head -80
  mkdir -p capturas
  adb exec-out run-as "${PAQUETE}" cat files/capturas/escuchar.png > "capturas/$modo.png" 2>/dev/null || true
  adb exec-out run-as "${PAQUETE}" cat files/capturas/escuchar.xml > "capturas/$modo.xml" 2>/dev/null || true
  ls -l "capturas/$modo.png" "capturas/$modo.xml" 2>/dev/null || true
  return $estado
}

# La app de Toby esta en espanol y el emulador arranca en ingles: se le pone el idioma
# a la app para que las capturas se vean como en su telefono.
adb root >/dev/null 2>&1 || true
sleep 2
adb shell "cmd locale set-app-locales ${PAQUETE} --locales es-VE" 2>&1 || true
adb shell "settings put system system_locales es-VE" 2>&1 || true

echo "--- modo claro"
adb shell cmd uimode night no
adb shell am force-stop "$PAQUETE" || true
set +e
correr_prueba claro
CLARO=$?
set -e

echo "--- modo oscuro"
adb shell cmd uimode night yes
adb shell am force-stop "$PAQUETE" || true
set +e
correr_prueba oscuro
OSCURO=$?
set -e

echo "--- archivos"
ls -la capturas
if [ ! -s capturas/claro.png ] || [ ! -s capturas/oscuro.png ]; then
  echo "Faltan capturas (prueba claro=$CLARO oscuro=$OSCURO)"
  exit 1
fi

python3 ci/contraste.py capturas/claro.png capturas/oscuro.png
