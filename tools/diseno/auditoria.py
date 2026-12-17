# -*- coding: utf-8 -*-
"""Comprueba la seccion "Prohibido" del sistema de diseno, punto por punto."""
import glob, io, re, sys

KT = [p for p in glob.glob("app/src/main/java/com/example/taurus/**/*.kt", recursive=True)]
UI = [p for p in KT if "/ui/" in p.replace("\\", "/")]

def buscar(patron, archivos=None, excluir=()):
    rx = re.compile(patron)
    golpes = []
    for p in (archivos or UI):
        norm = p.replace("\\", "/")
        if any(e in norm for e in excluir):
            continue
        for n, linea in enumerate(io.open(p, encoding="utf-8"), 1):
            if rx.search(linea):
                golpes.append("%s:%d: %s" % (norm.split("/taurus/")[-1], n, linea.strip()[:96]))
    return golpes

PRUEBAS = [
    ("Blanco puro de fondo o negro puro de texto",
     r"Color\(0xFFFFFFFF\)|Color\.White|Color\(0xFF000000\)|Color\.Black(?!\.copy)",
     None, ("ui/theme/Color.kt",)),
    ("Radios de 4dp u 8dp",
     r"RoundedCornerShape\(\s*(4|8)\.dp", None, ()),
    ("Bordes fuera de los campos de texto",
     r"\.border\(", None, ("CampoTaurus.kt", "BuscadorTaurus.kt", "FilaSeleccionable.kt",
            "SelectorTaurus.kt")),
    ("Sombras marcadas (mas de 8dp)",
     r"elevation = ([9-9]|[1-9][0-9]+)\.dp|shadow\(\s*(1[0-9]|[2-9][0-9])\.dp", None, ()),
    ("Degradados",
     r"Brush\.(vertical|horizontal|linear|radial)Gradient", None, ()),
    ("Paleta Material de 2014",
     r"0xFF1B5E20|0xFFF57F17|0xFFC62828", None, ()),
    ("Card de Material (trae sombra y radio corto)",
     r"^import androidx\.compose\.material3\.Card$|[^a-zA-Z]Card\(", None, ()),
    ("Texto por debajo de 13sp",
     r"fontSize = ([1-9]|1[0-2])\.sp", KT, ()),
    ("Cuerpo por debajo de 17sp (bodyLarge/Medium)",
     r"bodyLarge = TextStyle\([^)]*fontSize = (1[0-6])\.sp", KT, ()),
    ("Estrellas de calificacion o corazones de favorito",
     r"Icons\.[A-Za-z.]*\.(Star|Favorite)|ic_star|ic_favorite", KT, ()),
    ("Cualquier cosa de leche",
     r"(?i)\bleche|ordeñ|ordeni|lacte|litros de", None, ()),
    ("Menu de hamburguesa",
     r"Icons\.[A-Za-z.]*\.Menu|ic_menu|ModalNavigationDrawer", KT, ()),
    ("Mayuscula sostenida en rotulos",
     r'text = "[A-ZÁÉÍÓÚÑ][A-ZÁÉÍÓÚÑ ]{3,}"|(?<!replaceFirstChar \{ it)\.uppercase\(\)', None, ()),
    ("Iconos de Material Icons en vez de Rounded",
     r"androidx\.compose\.material\.icons", KT, ("IconosTaurus.kt",)),
]

fallos = 0
for titulo, patron, archivos, excluir in PRUEBAS:
    golpes = buscar(patron, archivos, excluir)
    print("%-52s %s" % (titulo, "0" if not golpes else "%d  <-- REVISAR" % len(golpes)))
    for g in golpes[:6]:
        print("      " + g)
    fallos += len(golpes)

print()
print("pantallas: %d   componentes: %d" % (
    len(glob.glob("app/src/main/java/com/example/taurus/ui/feature/**/*Screen.kt", recursive=True)),
    len(glob.glob("app/src/main/java/com/example/taurus/ui/components/*.kt"))))
sys.exit(1 if fallos else 0)
