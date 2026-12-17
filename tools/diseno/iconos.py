# -*- coding: utf-8 -*-
"""Baja los Material Symbols Rounded que pide el diseno y los convierte a
vector drawables de Android.

Los SVG de Material Symbols vienen con viewBox="0 -960 960 960": el origen
esta 960 unidades arriba. VectorDrawable no admite desplazar el viewport, asi
que el trazo se envuelve en un <group> con translateY=960. Es la unica parte
no evidente de la conversion.
"""
import io
import os
import re
import sys
import urllib.request

DESTINO = "app/src/main/res/drawable"
BASE = "https://fonts.gstatic.com/s/i/short-term/release/materialsymbolsrounded/{nombre}/{relleno}/24px.svg"

# (nombre en Material Symbols, variantes)
ICONOS = [
    # Barra inferior: hace falta el relleno para el destino activo.
    ("home", ("default", "fill1")),
    ("pets", ("default", "fill1")),
    ("inventory_2", ("default", "fill1")),
    ("more_horiz", ("default",)),
    ("grass", ("default", "fill1")),
    # Accesos del bento y acciones
    ("monitor_weight", ("default",)),
    ("vaccines", ("default",)),
    ("swap_horiz", ("default",)),
    ("payments", ("default",)),
    ("nutrition", ("default",)),
    ("sell", ("default",)),
    ("shopping_cart", ("default",)),
    ("local_shipping", ("default",)),
    # Alertas y estados
    ("schedule", ("default",)),
    ("error", ("default",)),
    ("check_circle", ("default",)),
    ("cloud_upload", ("default",)),
    ("sync", ("default",)),
    ("cloud_off", ("default",)),
    # Navegacion y formularios
    ("arrow_back", ("default",)),
    ("arrow_forward", ("default",)),
    ("chevron_right", ("default",)),
    ("expand_more", ("default",)),
    ("search", ("default",)),
    ("share", ("default",)),
    ("add", ("default",)),
    ("remove", ("default",)),
    ("close", ("default",)),
    ("check", ("default",)),
    ("backspace", ("default",)),
    ("edit", ("default",)),
    ("delete", ("default",)),
    ("calendar_month", ("default",)),
    ("grid_view", ("default",)),
    ("settings", ("default",)),
    ("groups", ("default",)),
    ("location_on", ("default",)),
    ("trending_up", ("default",)),
    ("straighten", ("default",)),
    ("visibility", ("default",)),
    ("photo_camera", ("default",)),
    ("qr_code_scanner", ("default",)),
    ("north_east", ("default",)),
    ("south_east", ("default",)),
]

PLANTILLA = '''<?xml version="1.0" encoding="utf-8"?>
<!--
  Material Symbols Rounded, el juego de iconos del sistema de diseno.
  Generado desde el SVG oficial; no se edita a mano.
-->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="960"
    android:viewportHeight="960"
    android:tint="?attr/colorControlNormal">
    <group android:translateY="960">
{trazos}    </group>
</vector>
'''


def convertir(svg):
    trazos = re.findall(r'<path[^>]*\sd="([^"]+)"', svg)
    if not trazos:
        return None
    salida = ""
    for d in trazos:
        salida += '        <path\n'
        salida += '            android:fillColor="@android:color/white"\n'
        salida += '            android:pathData="%s" />\n' % d
    return PLANTILLA.format(trazos=salida)


def main():
    os.makedirs(DESTINO, exist_ok=True)
    hechos, fallos = 0, []
    for nombre, variantes in ICONOS:
        for relleno in variantes:
            url = BASE.format(nombre=nombre, relleno=relleno)
            sufijo = "_fill" if relleno == "fill1" else ""
            archivo = os.path.join(DESTINO, "ic_%s%s.xml" % (nombre, sufijo))
            try:
                peticion = urllib.request.Request(url, headers={"User-Agent": "curl/8"})
                svg = urllib.request.urlopen(peticion, timeout=30).read().decode("utf-8")
            except Exception as exc:
                fallos.append("%s/%s: %s" % (nombre, relleno, exc))
                continue
            xml = convertir(svg)
            if xml is None:
                fallos.append("%s/%s: el SVG no trae ningun trazo" % (nombre, relleno))
                continue
            io.open(archivo, "w", encoding="utf-8", newline="\n").write(xml)
            hechos += 1
    print("iconos escritos: %d" % hechos)
    for f in fallos:
        print("FALLO " + f)
    return 1 if fallos else 0


sys.exit(main())
