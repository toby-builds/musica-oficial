#!/usr/bin/env bash
# Corre dentro del emulador ya encendido: instala la app, la prueba en modo claro y en
# modo oscuro, y saca las dos capturas de Escuchar.
#
# Se instala y se lanza la prueba a mano (no con la tarea de Gradle) porque Gradle
# desinstala la app al terminar, y con la app desinstalada no se pueden sacar las
# capturas de su almacenamiento interno.
set -uo pipefail

PAQUETE="org.fossify.musicplayer.debug"
PRUEBA="${PAQUETE}.test"
RUNNER="androidx.test.runner.AndroidJUnitRunner"
CLASE="org.fossify.musicplayer.EscucharCapturaTest"
CLASE_LETRAS="org.fossify.musicplayer.LetrasCapturaTest"

sudo apt-get update -qq
sudo apt-get install -y -qq ffmpeg fonts-dejavu-core python3-pil
pip3 install --quiet --break-system-packages numpy 2>/dev/null || pip3 install --quiet numpy 2>/dev/null || true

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

# El telefono de Toby esta en espanol; el emulador arranca en ingles. Se cambia el
# idioma del sistema para que las capturas se vean como en su telefono.
adb root >/dev/null 2>&1 || true
adb wait-for-device
adb shell "setprop persist.sys.locale es-VE" >/dev/null 2>&1 || true
adb shell "setprop persist.sys.language es; setprop persist.sys.country VE" >/dev/null 2>&1 || true
adb shell stop >/dev/null 2>&1 || true
sleep 3
adb shell start >/dev/null 2>&1 || true
adb wait-for-device
for i in $(seq 1 60); do
  if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then break; fi
  sleep 2
done
echo "idioma: $(adb shell getprop persist.sys.locale | tr -d '\r')"

chmod +x gradlew
set -o pipefail
./gradlew --no-daemon :app:assembleFossDebug :app:assembleFossDebugAndroidTest > /tmp/build-prueba.log 2>&1
ESTADO_BUILD=$?
tail -15 /tmp/build-prueba.log
if [ $ESTADO_BUILD -ne 0 ]; then
  echo "No compilaron los APK de prueba"
  exit 1
fi

APK=$(ls app/build/outputs/apk/foss/debug/*.apk | head -1)
TAPK=$(ls app/build/outputs/apk/androidTest/foss/debug/*.apk | head -1)
echo "app: $APK"
echo "prueba: $TAPK"

correr_prueba() {
  local modo="$1"
  if [ "${2:-}" != "sin-reinstalar" ]; then
    adb uninstall "$PRUEBA" >/dev/null 2>&1 || true
    adb uninstall "$PAQUETE" >/dev/null 2>&1 || true
    adb install -r -g "$APK" >/dev/null 2>&1 || adb install -r "$APK"
    adb install -r "$TAPK" >/dev/null 2>&1
  fi
  adb shell cmd locale set-app-locales "$PAQUETE" --locales es-VE >/dev/null 2>&1 || true
  local estado=0
  for clase in "$CLASE" "$CLASE_LETRAS"; do
    local corto="${clase##*.}"
    adb shell am instrument -w -e class "$clase" "$PRUEBA/$RUNNER" > "/tmp/instr-$modo-$corto.log" 2>&1
    local uno=$?
    cat "/tmp/instr-$modo-$corto.log"
    if grep -q 'FAILURES' "/tmp/instr-$modo-$corto.log"; then
      echo "La prueba $corto fallo en modo $modo"
      estado=1
    elif [ $uno -ne 0 ]; then
      estado=$uno
    fi
  done
  mkdir -p capturas
  for pantalla in escuchar novedades biblioteca buscar letra-con-tiempos letra-sin-tiempos; do
    adb exec-out run-as "$PAQUETE" cat "files/capturas/$pantalla.png" > "capturas/$modo-$pantalla.png" 2>/dev/null
  done
  adb exec-out run-as "$PAQUETE" cat files/capturas/pantalla.xml > "capturas/$modo.xml" 2>/dev/null
  adb exec-out run-as "$PAQUETE" cat files/capturas/letra-sin-tiempos.xml > "capturas/$modo-letra-sin-tiempos.xml" 2>/dev/null
  adb logcat -d -v brief > "capturas/$modo-logcat.txt" 2>/dev/null
  adb logcat -c >/dev/null 2>&1
  ls -l capturas/ 2>/dev/null
  return $estado
}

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
correr_prueba oscuro sin-reinstalar
OSCURO=$?
set -e

echo "--- archivos"
ls -la capturas
for captura in claro-escuchar oscuro-escuchar claro-novedades oscuro-novedades claro-letra-con-tiempos oscuro-letra-con-tiempos claro-letra-sin-tiempos oscuro-letra-sin-tiempos; do
  if [ ! -s "capturas/$captura.png" ]; then
    echo "Falta la captura $captura (prueba claro=$CLARO oscuro=$OSCURO)"
    exit 1
  fi
done

python3 ci/contraste.py capturas/claro-escuchar.png capturas/oscuro-escuchar.png
