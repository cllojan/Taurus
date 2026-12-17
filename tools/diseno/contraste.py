# -*- coding: utf-8 -*-
"""El sistema de diseno exige 7:1 en texto y 3:1 en bordes, en los dos modos.
Aqui se comprueba par por par, que es la unica forma de saberlo."""
import io, re, sys

KT = io.open("app/src/main/java/com/example/taurus/ui/theme/Color.kt", encoding="utf-8").read()
C = {k: v for k, v in re.findall(r"^val (\w+) = Color\(0xFF([0-9A-Fa-f]{6})\)", KT, re.M)}

def lum(hx):
    def canal(v):
        v = int(hx[v:v+2], 16) / 255.0
        return v / 12.92 if v <= 0.04045 else ((v + 0.055) / 1.055) ** 2.4
    return 0.2126 * canal(0) + 0.7152 * canal(2) + 0.0722 * canal(4)

def ratio(a, b):
    la, lb = lum(C[a]), lum(C[b])
    hi, lo = max(la, lb), min(la, lb)
    return (hi + 0.05) / (lo + 0.05)

TEXTO = [
    # claro
    ("Tinta", "Fondo"), ("Tinta", "Contenedor"), ("Tinta", "ContenedorAlto"),
    ("TintaSuave", "Fondo"), ("TintaSuave", "Contenedor"),
    ("SobreVerde", "Verde"), ("SobreVerdeContenedor", "VerdeContenedor"),
    ("SobreAmbarContenedor", "AmbarContenedor"),
    ("SobreRojoContenedor", "RojoContenedor"),
    ("Verde", "Fondo"), ("Verde", "Contenedor"),
    ("Ambar", "Fondo"), ("Rojo", "Fondo"),
    ("VerdeCabeceraSuave", "Verde"),
    # oscuro
    ("TintaOscuro", "FondoOscuro"), ("TintaOscuro", "ContenedorOscuro"),
    ("TintaSuaveOscuro", "FondoOscuro"), ("TintaSuaveOscuro", "ContenedorOscuro"),
    ("SobreVerdeOscuro", "VerdeOscuro"),
    ("SobreVerdeContenedorOscuro", "VerdeContenedorOscuro"),
    ("SobreAmbarContenedorOscuro", "AmbarContenedorOscuro"),
    ("SobreRojoContenedorOscuro", "RojoContenedorOscuro"),
    ("VerdeOscuro", "FondoOscuro"), ("AmbarOscuro", "FondoOscuro"),
    ("RojoOscuro", "FondoOscuro"),
]
BORDE = [("BordeCampo", "Fondo"), ("BordeCampo", "ContenedorAlto"),
         ("BordeCampoOscuro", "FondoOscuro"), ("BordeCampoOscuro", "ContenedorOscuro")]

malos = []
print("texto, minimo 7:1")
for a, b in TEXTO:
    r = ratio(a, b)
    marca = "" if r >= 7 else "   <-- NO LLEGA"
    if r < 7:
        malos.append((a, b, r))
    print("  %-34s sobre %-24s %5.2f:1%s" % (a, b, r, marca))
print("bordes, minimo 3:1")
for a, b in BORDE:
    r = ratio(a, b)
    marca = "" if r >= 3 else "   <-- NO LLEGA"
    if r < 3:
        malos.append((a, b, r))
    print("  %-34s sobre %-24s %5.2f:1%s" % (a, b, r, marca))
print()
print("pares comprobados: %d   por debajo del minimo: %d" % (len(TEXTO) + len(BORDE), len(malos)))
sys.exit(1 if malos else 0)
