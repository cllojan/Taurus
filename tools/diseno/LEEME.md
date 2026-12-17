# Comprobaciones del sistema de diseño

Cuatro guiones que verifican que la app sigue al sistema de diseño de
`design/taurus_sistema_de_dise_o.md`, más el que generó los iconos. Se corren
desde la raíz del repositorio y devuelven código de salida distinto de cero si
algo no cuadra, así que sirven igual a mano o en un gancho.

```
python -I tools/diseno/paleta.py      # cada color del tema contra el documento
python -I tools/diseno/medidas.py     # radios, espaciado y escala tipográfica
python -I tools/diseno/contraste.py   # 7:1 en texto y 3:1 en bordes, los dos modos
python -I tools/diseno/auditoria.py   # la lista de "Prohibido", punto por punto
```

`contraste.py` es el que más vale la pena correr antes de meter un color nuevo:
el documento **afirma** que su paleta pasa 7:1 y cuatro de sus valores no
llegaban. La regla manda sobre la tabla, y los cuatro ajustes están anotados en
`ui/theme/Color.kt` y declarados como excepción en `paleta.py` para que el resto
siga vigilado.

`iconos.py` baja los Material Symbols Rounded del juego oficial y los convierte
a vectores de Android. Solo hace falta para **agregar** un icono: los que ya
están viven en `app/src/main/res/drawable` y se nombran por su papel en
`ui/theme/IconosTaurus.kt`.
