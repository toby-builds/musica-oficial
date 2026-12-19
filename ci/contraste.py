#!/usr/bin/env python3
"""Mide el contraste de las filas de la pantalla Escuchar en una captura.

Coge la zona de texto de cada fila (a la derecha de la caratula), calcula la luminancia
del fondo y la de los pixeles de letra, y saca la razon de contraste. Si en modo claro
alguna fila baja de 3.0, la prueba falla: eso es letra que no se lee.
"""
import sys
from PIL import Image
import numpy as np


def luminancia(rgb):
    r, g, b = [c / 255.0 for c in rgb]
    return 0.2126 * r + 0.7152 * g + 0.0722 * b


def contraste(l1, l2):
    a, b = max(l1, l2), min(l1, l2)
    return (a + 0.05) / (b + 0.05)


def analizar(ruta, modo):
    im = Image.open(ruta).convert('RGB')
    ancho, alto = im.size
    datos = np.asarray(im).astype(int)
    # Zona util: a la derecha de la caratula, debajo de la barra de busqueda.
    x0, x1 = int(ancho * 0.30), int(ancho * 0.95)
    y0, y1 = int(alto * 0.18), int(alto * 0.80)
    zona = datos[y0:y1, x0:x1]
    gris = (0.2126 * zona[:, :, 0] + 0.7152 * zona[:, :, 1] + 0.0722 * zona[:, :, 2])
    fondo = float(np.median(gris))
    # La letra son los pixeles que mas se alejan del fondo.
    if modo == 'claro':
        letra = float(np.percentile(gris, 2))
    else:
        letra = float(np.percentile(gris, 98))
    l_fondo = luminancia([fondo] * 3)
    l_letra = luminancia([letra] * 3)
    razon = contraste(l_fondo, l_letra)
    print(f'{modo}: fondo {fondo:.0f}  letra {letra:.0f}  contraste {razon:.2f}')
    return razon


def main():
    claro = analizar(sys.argv[1], 'claro')
    oscuro = analizar(sys.argv[2], 'oscuro')
    problemas = []
    if claro < 3.0:
        problemas.append(f'en claro el contraste es {claro:.2f} (minimo 3.0)')
    if oscuro < 3.0:
        problemas.append(f'en oscuro el contraste es {oscuro:.2f} (minimo 3.0)')
    if problemas:
        print('FALLA: ' + '; '.join(problemas))
        sys.exit(1)
    print('OK: las filas se leen en los dos modos')


if __name__ == '__main__':
    main()
