# -*- coding: utf-8 -*-
"""Comprueba que cada color del tema es el que dice el sistema de diseno."""
import io, re, sys

SISTEMA = io.open("design/taurus_sistema_de_dise_o.md", encoding="utf-8").read()
COLOR_KT = io.open("app/src/main/java/com/example/taurus/ui/theme/Color.kt",
                   encoding="utf-8").read()

# El YAML de colores del documento, por modo.
bloque = re.search(r"```yaml\ncolors:\n(.*?)```", SISTEMA, re.S).group(1)
esperado = {"light": {}, "dark": {}}
modo = None
for linea in bloque.splitlines():
    m = re.match(r"^  (light|dark):\s*$", linea)
    if m:
        modo = m.group(1)
        continue
    m = re.match(r'^    ([a-z0-9-]+): "(#[0-9A-Fa-f]{6})"\s*$', linea)
    if m and modo:
        esperado[modo][m.group(1)] = m.group(2).upper()

# Como se llama cada token del diseno en el tema de Kotlin.
NOMBRES = {
    "surface": "Fondo",
    "surface-container": "Contenedor",
    "surface-container-lowest": "ContenedorAlto",
    "on-surface": "Tinta",
    "on-surface-variant": "TintaSuave",
    "primary": "Verde",
    "on-primary": "SobreVerde",
    "header-muted": "VerdeCabeceraSuave",
    "primary-container": "VerdeContenedor",
    "on-primary-container": "SobreVerdeContenedor",
    "warning": "Ambar",
    "warning-container": "AmbarContenedor",
    "on-warning-container": "SobreAmbarContenedor",
    "error": "Rojo",
    "error-container": "RojoContenedor",
    "on-error-container": "SobreRojoContenedor",
    "outline": "BordeCampo",
}
SUFIJO = {"light": "", "dark": "Oscuro"}
# En oscuro el nombre lleva sufijo, salvo el que el diseno repite en los dos.
SIN_SUFIJO = {"header-muted"}

# Las cuatro desviaciones deliberadas: el documento afirma 7:1 y estos cuatro
# valores suyos no llegan. Manda la regla; el ajuste es de un paso de
# luminosidad. Quedan anotadas para que el resto siga vigilado.
DESVIACIONES = {
    ("light", "primary"): ("#005D37", "6,61:1 sobre el contenedor"),
    ("light", "warning"): ("#893C0D", "6,73:1 sobre el fondo"),
    ("light", "header-muted"): ("#ECF4EF", "5,56:1 sobre la cabecera"),
    ("dark", "header-muted"): ("#ECF4EF", "igual que en claro"),
    ("dark", "on-surface-variant"): ("#ADADA7", "6,29:1 sobre su contenedor"),
}

reales = dict(re.findall(r"^val (\w+) = Color\(0xFF([0-9A-Fa-f]{6})\)", COLOR_KT, re.M))
reales = {k: "#" + v.upper() for k, v in reales.items()}

fallos = []
comprobados = 0
for modo in ("light", "dark"):
    for token, valor in esperado[modo].items():
        if token not in NOMBRES:
            continue
        nombre = NOMBRES[token]
        if modo == "dark" and token not in SIN_SUFIJO:
            nombre += SUFIJO[modo]
        if nombre not in reales:
            fallos.append("%s/%s: falta %s en Color.kt" % (modo, token, nombre))
            continue
        comprobados += 1
        desvio = DESVIACIONES.get((modo, token))
        if desvio and reales[nombre] == desvio[0]:
            continue
        if reales[nombre] != valor:
            fallos.append("%s/%s: el diseno dice %s y %s vale %s"
                          % (modo, token, valor, nombre, reales[nombre]))

print("colores comprobados contra el documento: %d" % comprobados)
for f in fallos:
    print("  DISCREPA " + f)
print("coinciden todos" if not fallos else "%d discrepancias" % len(fallos))
sys.exit(1 if fallos else 0)
