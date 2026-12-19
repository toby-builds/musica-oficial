#!/usr/bin/env bash
# Comprobacion de que el APK abre y no se cierra. Corre dentro del emulador ya encendido.
# No compila la prueba de instrumentacion: instala el APK, lo abre, toca Novedades y el
# reproductor, y falla si en cualquier punto aparece un crash o el proceso deja de estar vivo.
set -uo pipefail

PAQUETE="org.fossify.musicplayer.debug"
mkdir -p capturas

sudo apt-get update -qq
sudo apt-get install -y -qq ffmpeg fonts-dejavu-core >/dev/null 2>&1 || true

APK=$(ls app/build/outputs/apk/foss/debug/*.apk 2>/dev/null | head -1)
if [ -z "$APK" ]; then
  echo "No hay APK compilado"
  exit 1
fi
echo "APK: $APK"

adb uninstall "$PAQUETE" >/dev/null 2>&1 || true
if ! adb install -r -g "$APK" > /tmp/instalacion.txt 2>&1; then
  cat /tmp/instalacion.txt
  echo "No se pudo instalar el APK"
  exit 1
fi
cat /tmp/instalacion.txt

# Musica de prueba: tres carpetas con musica inventada.
python3 - <<'PY' || true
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
for f in $(find /tmp/musica-prueba -name 'pista*.mp3' 2>/dev/null); do
  carpeta=$(basename "$(dirname "$f")")
  adb shell mkdir -p "/sdcard/Music/$carpeta"
  adb push "$f" "/sdcard/Music/$carpeta/" >/dev/null 2>&1 || true
done

# Telefono en espanol, como el de Toby.
adb root >/dev/null 2>&1 || true
adb wait-for-device
adb shell "setprop persist.sys.locale es-VE" >/dev/null 2>&1 || true
adb shell stop >/dev/null 2>&1 || true
sleep 3
adb shell start >/dev/null 2>&1 || true
adb wait-for-device
for i in $(seq 1 60); do
  if [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; then break; fi
  sleep 2
done

TAMANO=$(adb shell wm size 2>/dev/null | tr -d '\r' | awk '{print $NF}')
ANCHO=${TAMANO%x*}
ALTO=${TAMANO#*x}
case "$ANCHO" in
  ''|*[!0-9]*) ANCHO=1080 ;;
esac
case "$ALTO" in
  ''|*[!0-9]*) ALTO=2400 ;;
esac
echo "pantalla $ANCHO x $ALTO"

adb logcat -c >/dev/null 2>&1 || true
adb shell monkey -p "$PAQUETE" -c android.intent.category.LAUNCHER 1 > /dev/null 2>&1 || true
for i in $(seq 1 30); do
  if [ -n "$(adb shell pidof "$PAQUETE" 2>/dev/null | tr -d '\r')" ]; then break; fi
  sleep 2
done
sleep 12

fallo=0

revisar() {
  local nombre="$1"
  adb shell screencap -p "/sdcard/$nombre.png" >/dev/null 2>&1 || true
  adb pull "/sdcard/$nombre.png" "capturas/$nombre.png" >/dev/null 2>&1 || true
  adb logcat -d -v brief > "capturas/log-$nombre.txt" 2>/dev/null || true
  if grep -q "FATAL EXCEPTION" "capturas/log-$nombre.txt" 2>/dev/null; then
    echo "CRASH en $nombre"
    grep -A 12 "FATAL EXCEPTION" "capturas/log-$nombre.txt" | head -20
    fallo=1
  fi
  local pid
  pid=$(adb shell pidof "$PAQUETE" 2>/dev/null | tr -d '\r')
  if [ -z "$pid" ]; then
    echo "El proceso de la app no esta vivo en $nombre"
    fallo=1
  else
    echo "viva en $nombre (pid $pid)"
  fi
  adb logcat -c >/dev/null 2>&1 || true
}

cat > /tmp/busca_cancion.py <<'PYFIN'
import re
import xml.etree.ElementTree as ET

try:
    root = ET.parse('/tmp/ui.xml').getroot()
except Exception:
    raise SystemExit

for node in root.iter('node'):
    texto = node.get('text') or ''
    if texto in ('Noche de Neon', 'Marea Alta', 'Fuego Lento'):
        m = re.findall(r'-?\d+', node.get('bounds', ''))
        if len(m) == 4:
            print((int(m[0]) + int(m[2])) // 2, (int(m[1]) + int(m[3])) // 2)
            break
PYFIN

revisar "1-inicio"

# Pestana Novedades (segunda de cuatro)
adb shell input tap $(( ANCHO / 8 + (ANCHO / 4) * 1 )) $(( ALTO - 80 )) >/dev/null 2>&1 || true
sleep 5
revisar "2-novedades"
if [ -f capturas/1-inicio.png ] && [ -f capturas/2-novedades.png ]; then
  if cmp -s capturas/1-inicio.png capturas/2-novedades.png; then
    echo "La pantalla no cambio al tocar Novedades: el toque no llego"
    fallo=1
  fi
fi

# Pestana Biblioteca y primera fila de la lista, que abre el reproductor
adb shell input tap $(( ANCHO / 8 + (ANCHO / 4) * 2 )) $(( ALTO - 80 )) >/dev/null 2>&1 || true
sleep 4
# Abrir una cancion: se busca su texto en el arbol de la pantalla y se toca ahi.
COORD=""
for intento in $(seq 1 6); do
  adb shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1 || true
  adb pull /sdcard/ui.xml /tmp/ui.xml >/dev/null 2>&1 || true
  COORD=$(python3 /tmp/busca_cancion.py 2>/dev/null || true)
  if [ -n "$COORD" ]; then break; fi
  echo "sin canciones en pantalla todavia (intento $intento)"
  sleep 4
done
if [ -n "$COORD" ]; then
  echo "tocando la cancion en $COORD"
  adb shell input tap $COORD >/dev/null 2>&1 || true
else
  echo "No encontre ninguna cancion en pantalla para abrir"
  fallo=1
fi
sleep 6
revisar "3-reproductor"
if [ -f capturas/2-novedades.png ] && [ -f capturas/3-reproductor.png ]; then
  if cmp -s capturas/2-novedades.png capturas/3-reproductor.png; then
    echo "La pantalla no cambio al abrir la cancion: el toque no llego"
    fallo=1
  fi
fi

ls -l capturas/
if [ "$fallo" -ne 0 ]; then
  echo "La app se cerro o no quedo viva: no se entrega"
  exit 1
fi
echo "La app abre y sigue viva en las tres pantallas"
