"""Erzeugt Modelle, Item-Definitionen und Texturen. Aufruf: python3 tools/gen_models.py (braucht Pillow)."""
import json, math, os
from PIL import Image

A = os.path.join(os.path.dirname(__file__), "../src/main/resources/assets/knifemod")
MATS = {"wooden": (156, 112, 62), "stone": (132, 134, 140), "copper": (201, 111, 72), "iron": (196, 203, 212),
        "golden": (240, 196, 62), "diamond": (84, 218, 210), "netherite": (78, 68, 76)}
mix = lambda c, f: tuple(max(0, min(255, int(v * f))) for v in c)

def tex(name, fn):
    im = Image.new("RGBA", (16, 16))
    for x in range(16):
        for y in range(16):
            im.putpixel((x, y), fn(x, y) + (255,))
    im.save(f"{A}/textures/item/{name}.png")

for m, c in MATS.items():
    tex("blade_" + m, lambda x, y: mix(c, 0.86 + 0.22 * x / 15 + (0.05 if (y + x // 3) % 7 == 0 else 0)))
    tex("edge_" + m, lambda x, y: mix(c, 1.28 + 0.06 * ((x + y) % 5 == 0)))
tex("grip", lambda x, y: mix((42, 44, 52), 0.7 if (y + x // 2) % 4 == 0 else 1.15 if (y + x // 2) % 4 == 1 else 1.0))
tex("metal", lambda x, y: mix((112, 117, 128), 0.85 + 0.35 * (1 - abs(x - 6) / 10)))
tex("pin", lambda x, y: mix((222, 184, 96), 1.2 if x < 7 and y < 7 else 0.9))
tex("hole", lambda x, y: (14, 14, 18))

def box(x0, y0, z0, x1, y1, z1, t):
    r = lambda v: round(v, 3)
    w, h, d = (min(16, max(1, v)) for v in (x1 - x0, y1 - y0, z1 - z0))
    size = {"north": (w, h), "south": (w, h), "east": (d, h), "west": (d, h), "up": (w, d), "down": (w, d)}
    return {"from": [r(x0), r(y0), r(z0)], "to": [r(x1), r(y1), r(z1)],
            "faces": {f: {"uv": [0, 0, r(s[0]), r(s[1])], "texture": "#" + t} for f, s in size.items()}}

def slab(x0, y0, x1, y1, t, th):
    return box(x0, y0, 8 - th / 2, x1, y1, 8 + th / 2, t)

def interp(pts, y):
    for (ya, va), (yb, vb) in zip(pts, pts[1:]):
        if y <= yb:
            return va + (vb - va) * (y - ya) / (yb - ya)
    return pts[-1][1]

def blade(m, left, right, edges="r", th=0.46, step=0.45):
    """Klinge aus feinen Scheiben: glatte Kontur, dünne helle Schneide."""
    out, y0, y1 = [], left[0][0], left[-1][0]
    n = math.ceil((y1 - y0) / step)
    for i in range(n):
        a, b = y0 + (y1 - y0) * i / n, y0 + (y1 - y0) * (i + 1) / n
        l, r = interp(left, (a + b) / 2), interp(right, (a + b) / 2)
        e = min(0.42, (r - l) / 2)
        le = l + (e if "l" in edges else 0)
        re = r - (e if "r" in edges else 0)
        if re - le > 0.02: out.append(slab(le, a, re, b, "blade_" + m, th))
        if le > l: out.append(slab(l, a, le, b, "edge_" + m, th * 0.55))
        if r > re: out.append(slab(re, a, r, b, "edge_" + m, th * 0.55))
    return out

def grip(y0, y1, cx=8.0, w=1.8):
    out = [box(cx - w / 2, y0, 7.35, cx + w / 2, y1, 8.65, "grip"),
           box(cx - w / 2 + 0.2, y0, 7.2, cx + w / 2 - 0.2, y1, 8.8, "grip")]
    for y in (y0 + 1.1, y1 - 1.5):
        out.append(box(cx - 0.3, y, 7.1, cx + 0.3, y + 0.6, 8.9, "pin"))
    return out

def metal(x0, y0, x1, y1, th=1.8):
    return box(x0, y0, 8 - th / 2, x1, y1, 8 + th / 2, "metal")

def ring(cx, cy, r, w=0.75):
    out = []
    for i in range(20):
        a = math.tau * i / 20
        x, y = cx + r * math.cos(a), cy + r * math.sin(a)
        th = 1.2 + 0.004 * i  # minimal versetzt gegen Z-Fighting
        out.append(metal(x - w / 2, y - w / 2, x + w / 2, y + w / 2, th))
    return out

def write(name, elements):
    used = {f["texture"][1:] for e in elements for f in e["faces"].values()}
    textures = {t: "knifemod:item/" + t for t in sorted(used)}
    textures["particle"] = textures[sorted(used)[0]]
    json.dump({"textures": textures, "elements": elements}, open(f"{A}/models/item/{name}.json", "w"))
    json.dump({"model": {"type": "minecraft:model", "model": "knifemod:item/" + name}},
              open(f"{A}/items/{name}.json", "w"))

for m in MATS:
    # Messer (Clip Point)
    write("knife_" + m, grip(3, 10) + [metal(6.8, 2, 9.2, 3, 1.85), metal(6, 10, 10, 10.9, 1.9)]
          + blade(m, [(10.9, 6.9), (18, 6.9), (19.5, 7.5), (22.4, 8.9)], [(10.9, 9.1), (17, 9.3), (20, 9.4), (22.4, 9.0)])
          + [slab(7.4, 11.6, 7.75, 17, "metal", 0.54)])
    # Karambit: Ring unten, Sichelklinge
    write("karambit_" + m, ring(8, 8, 1.9) + grip(9.9, 16, 8.1) + [metal(6.9, 16, 9.6, 17, 1.85)]
          + blade(m, [(17, 7.2), (19, 7.6), (21, 8.6), (23, 10.3), (24.6, 12.4)],
                  [(17, 9.6), (19, 10.6), (21, 11.8), (23, 12.6), (24.6, 12.7)]))
    # Dolch: zweischneidig mit Mittelgrat
    write("dagger_" + m, grip(3.2, 10, w=1.5) + [metal(7.2, 1.6, 8.8, 3.2), metal(5.4, 10, 10.6, 10.8, 1.7),
          metal(5.2, 10.5, 6, 11.6, 1.6), metal(10, 10.5, 10.8, 11.6, 1.6)]
          + blade(m, [(10.8, 6.8), (13, 7.0), (20, 6.9), (23.6, 7.95)], [(10.8, 9.2), (13, 9.0), (20, 9.1), (23.6, 8.05)], "lr")
          + [slab(7.82, 11, 8.18, 21, "metal", 0.62)])
    # Kunai: Ring am Ende, Blattklinge
    write("kunai_" + m, ring(8, 2.2, 1.5, 0.65) + grip(3.8, 10.2, w=1.3) + [metal(7.1, 10.2, 8.9, 11.2, 1.6)]
          + blade(m, [(11.2, 7.4), (14.2, 5.4), (22.5, 8)], [(11.2, 8.6), (14.2, 10.6), (22.5, 8)], "lr", 0.55)
          + [slab(7.8, 11.2, 8.2, 20, "metal", 0.72)])
    # Butterfly-Klinge
    write("bali_blade_" + m, [metal(7.1, 7, 8.9, 9.2, 0.6)]
          + blade(m, [(9.2, 7.15), (16.5, 7.15), (20.2, 8.1)], [(9.2, 8.95), (15, 9.05), (18, 8.9), (20.2, 8.2)])
          + [slab(7.5, 10, 7.8, 15.5, "metal", 0.54)])

for side in "ab":
    h = [box(7.45, -3.6, 7.3, 8.55, 8.7, 8.7, "grip"), box(7.4, 8.7, 7.27, 8.6, 9.1, 8.73, "metal"),
         box(7.4, -4, 7.27, 8.6, -3.6, 8.73, "metal"), box(7.7, 7.7, 7.15, 8.3, 8.3, 8.85, "pin")]
    h += [box(7.75, y, 7.25, 8.25, y + 1.3, 8.75, "hole") for y in (-1.6, 0.8, 3.2, 5.6)]
    if side == "b": h.append(box(7.65, -4.9, 7.6, 8.35, -4, 8.4, "pin"))
    write("bali_handle_" + side, h)
