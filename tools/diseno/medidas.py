# -*- coding: utf-8 -*-
"""Comprueba radios, espaciado y escala tipografica contra el documento."""
import io, re, sys

SISTEMA = io.open("design/taurus_sistema_de_dise_o.md", encoding="utf-8").read()
DIM = io.open("app/src/main/java/com/example/taurus/ui/theme/Dimensiones.kt", encoding="utf-8").read()
TIPO = io.open("app/src/main/java/com/example/taurus/ui/theme/Type.kt", encoding="utf-8").read()

fallos = []
hechos = 0

# --- Radios ---
bloque = re.search(r"```yaml\nrounded:\n(.*?)```", SISTEMA, re.S).group(1)
radios = dict(re.findall(r"^\s+(\w+): (\d+)px\s*$", bloque, re.M))
RADIO_KT = {"md": "radioCampo", "lg": "radioTarjeta", "xl": "radioCabecera", "2xl": "radioHoja"}
valores = dict(re.findall(r"val (\w+) = (\d+)\.dp", DIM))
for clave, nombre in RADIO_KT.items():
    hechos += 1
    if valores.get(nombre) != radios[clave]:
        fallos.append("radio %s: el diseno dice %spx y %s vale %s"
                      % (clave, radios[clave], nombre, valores.get(nombre)))

# --- Espaciado ---
bloque = re.search(r"```yaml\nspacing:\n(.*?)```", SISTEMA, re.S).group(1)
esp = dict(re.findall(r"^\s+([\w-]+): (\d+)px\s*$", bloque, re.M))
ESP_KT = {
    "gutter-xs": "espacioXS", "gutter-sm": "espacioSM", "gutter-md": "espacioMD",
    "gutter-base": "espacioLG", "page-margin": "margen", "gutter-lg": "espacioXL",
    "section": "entreSecciones", "gutter-xl": "espacio2XL",
}
for clave, nombre in ESP_KT.items():
    hechos += 1
    if valores.get(nombre) != esp[clave]:
        fallos.append("espacio %s: el diseno dice %spx y %s vale %s"
                      % (clave, esp[clave], nombre, valores.get(nombre)))

# --- Tipografia ---
bloque = re.search(r"```yaml\ntypography:\n(.*?)```", SISTEMA, re.S).group(1)
tipos = {}
actual = None
for linea in bloque.splitlines():
    m = re.match(r"^  ([\w-]+):\s*$", linea)
    if m:
        actual = m.group(1); tipos[actual] = {}
        continue
    m = re.match(r"^    (\w+): \"?([\w.-]+?)\"?(px)?\s*$", linea)
    if m and actual:
        tipos[actual][m.group(1)] = m.group(2)

TIPO_KT = {
    "display-lg": "displayLarge", "display-md": "displayMedium",
    "headline-lg": "headlineLarge", "headline-md": "headlineMedium",
    "title-lg": "titleLarge", "body-lg": "bodyLarge",
    "title-md": "titleMedium", "body-md": "bodySmall",
    "label-lg": "labelMedium", "label-md": "labelSmall",
}
for clave, nombre in TIPO_KT.items():
    m = re.search(nombre + r" = TextStyle\((.*?)\n    \)", TIPO, re.S)
    if not m:
        fallos.append("tipografia %s: falta %s en Type.kt" % (clave, nombre)); continue
    tam = re.search(r"fontSize = (\d+)\.sp", m.group(1))
    hechos += 1
    if not tam or tam.group(1) != tipos[clave]["fontSize"]:
        fallos.append("tipografia %s: el diseno dice %spx y %s vale %s"
                      % (clave, tipos[clave]["fontSize"], nombre,
                         tam.group(1) if tam else "?"))

print("medidas comprobadas contra el documento: %d" % hechos)
for f in fallos:
    print("  DISCREPA " + f)
print("coinciden todas" if not fallos else "%d discrepancias" % len(fallos))
sys.exit(1 if fallos else 0)
