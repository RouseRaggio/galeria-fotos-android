"""Genera fotos ilustradas (sin derechos de autor) para la app de galeria."""
import math
import random
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFilter

W, H = 600, 800
OUT = Path(sys.argv[1])
OUT.mkdir(parents=True, exist_ok=True)


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(3))


def gradiente(img, top, bottom, y0=0, y1=H):
    d = ImageDraw.Draw(img)
    for y in range(y0, y1):
        t = (y - y0) / max(1, (y1 - y0 - 1))
        d.line([(0, y), (W, y)], fill=lerp(top, bottom, t))


def ruido(img, cantidad=9000, fuerza=12, seed=1):
    rnd = random.Random(seed)
    px = img.load()
    for _ in range(cantidad):
        x, y = rnd.randrange(W), rnd.randrange(H)
        r, g, b = px[x, y][:3]
        k = rnd.randint(-fuerza, fuerza)
        px[x, y] = (max(0, min(255, r + k)), max(0, min(255, g + k)), max(0, min(255, b + k)))


def montanas(d, base, alto, color, seed, picos=6):
    rnd = random.Random(seed)
    pts = [(0, H)]
    x = 0
    paso = W / picos
    while x <= W + paso:
        pts.append((x, base - rnd.randint(int(alto * 0.4), alto)))
        x += paso / 2
        pts.append((x, base - rnd.randint(0, int(alto * 0.35))))
        x += paso / 2
    pts.append((W, H))
    d.polygon(pts, fill=color)


def sol(img, cx, cy, r, color, halo):
    capa = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(capa)
    for i in range(6, 0, -1):
        rr = r + i * 18
        d.ellipse([cx - rr, cy - rr, cx + rr, cy + rr], fill=halo + (22,))
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=color + (255,))
    img.alpha_composite(capa.filter(ImageFilter.GaussianBlur(3)))


def guardar(img, nombre):
    img = img.convert("RGB")
    ruido(img, seed=hash(nombre) % 1000)
    img.save(OUT / f"{nombre}.jpg", quality=80)


# 1. Ciudad al atardecer
def ciudad():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (255, 170, 110), (120, 90, 160))
    sol(img, 300, 430, 60, (255, 230, 170), (255, 200, 140))
    d = ImageDraw.Draw(img)
    rnd = random.Random(2)
    x = -10
    while x < W:
        w = rnd.randint(45, 90)
        h = rnd.randint(200, 480)
        d.rectangle([x, H - h, x + w, H], fill=(48, 42, 70))
        for wy in range(H - h + 15, H - 10, 22):
            for wx in range(x + 8, x + w - 10, 16):
                if rnd.random() < 0.35:
                    d.rectangle([wx, wy, wx + 6, wy + 9], fill=(255, 214, 120))
        x += w + rnd.randint(4, 14)
    guardar(img, "foto_ciudad")


# 2. Montanas y lago
def montanas_lago():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (130, 190, 240), (220, 240, 255), 0, 480)
    d = ImageDraw.Draw(img)
    montanas(d, 470, 260, (120, 140, 170), 3)
    montanas(d, 500, 180, (70, 100, 120), 4, 5)
    gradiente(img, (60, 130, 150), (20, 70, 90), 500, H)
    d = ImageDraw.Draw(img)
    for y in range(520, H, 14):
        d.line([(random.randint(0, 200), y), (random.randint(300, W), y)], fill=(110, 170, 190), width=2)
    d.polygon([(150, 700), (450, 700), (400, 760), (200, 760)], fill=(140, 80, 40))
    d.rectangle([295, 600, 302, 700], fill=(90, 60, 40))
    guardar(img, "foto_montanas")


# 3. Playa al atardecer
def playa():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (250, 120, 90), (255, 210, 140), 0, 420)
    sol(img, 300, 400, 70, (255, 240, 200), (255, 180, 120))
    gradiente(img, (40, 120, 170), (90, 180, 200), 420, 600)
    gradiente(img, (240, 210, 160), (220, 180, 130), 600, H)
    d = ImageDraw.Draw(img)
    for y in range(430, 600, 12):
        d.line([(280, y), (320, y)], fill=(255, 220, 170), width=3)
    d.arc([-100, 570, 700, 650], 180, 360, fill=(255, 255, 255), width=6)
    # palmera
    d.line([(90, 800), (130, 420)], fill=(70, 50, 40), width=14)
    for ang in range(0, 360, 50):
        a = math.radians(ang)
        d.line([(130, 420), (130 + 130 * math.cos(a), 420 + 60 * math.sin(a) + 30)], fill=(30, 80, 50), width=12)
    guardar(img, "foto_playa")


# 4. Desierto
def desierto():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (120, 180, 230), (250, 220, 180), 0, H)
    sol(img, 460, 160, 45, (255, 250, 220), (255, 240, 200))
    d = ImageDraw.Draw(img)
    for i, (c, b) in enumerate([((230, 160, 90), 470), ((210, 130, 70), 560), ((190, 110, 60), 680)]):
        pts = [(0, H)]
        for x in range(0, W + 20, 20):
            pts.append((x, b + 50 * math.sin(x / (90 + i * 30) + i)))
        pts.append((W, H))
        d.polygon(pts, fill=c)
    # cactus
    d.rounded_rectangle([110, 520, 140, 720], 14, fill=(50, 110, 60))
    d.rounded_rectangle([75, 570, 100, 640], 12, fill=(50, 110, 60))
    d.rectangle([90, 630, 115, 650], fill=(50, 110, 60))
    guardar(img, "foto_desierto")


# 5. Bosque
def bosque():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (200, 230, 220), (150, 190, 160))
    d = ImageDraw.Draw(img)
    rnd = random.Random(5)
    for capa, color in enumerate([(110, 150, 120), (60, 110, 80), (30, 70, 50)]):
        for _ in range(9):
            x = rnd.randint(-40, W)
            base = 560 + capa * 90
            alto = rnd.randint(260, 420)
            ancho = alto * 0.35
            d.polygon([(x, base - alto), (x - ancho, base), (x + ancho, base)], fill=color)
            d.rectangle([x - 6, base, x + 6, base + 40], fill=(70, 50, 35))
    d.rectangle([0, 760, W, H], fill=(40, 60, 35))
    guardar(img, "foto_bosque")


# 6. Noche estrellada
def noche():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (10, 15, 45), (60, 50, 110))
    d = ImageDraw.Draw(img)
    rnd = random.Random(6)
    for _ in range(260):
        x, y, r = rnd.randrange(W), rnd.randrange(560), rnd.choice([1, 1, 1, 2])
        d.ellipse([x, y, x + r, y + r], fill=(255, 255, 230))
    sol(img, 430, 170, 45, (245, 245, 225), (200, 200, 255))
    d = ImageDraw.Draw(img)
    d.ellipse([405, 140, 470, 200], fill=(20, 25, 60))
    montanas(d, 640, 140, (20, 25, 40), 7, 4)
    d.rectangle([200, 600, 260, 650], fill=(30, 30, 40))
    d.polygon([(190, 600), (230, 565), (270, 600)], fill=(30, 30, 40))
    d.rectangle([222, 620, 238, 640], fill=(255, 210, 120))
    guardar(img, "foto_noche")


# 7. Globos
def globos():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (90, 170, 235), (200, 230, 250))
    d = ImageDraw.Draw(img)
    for (x, y, r, c) in [(180, 250, 80, (230, 70, 70)), (420, 180, 55, (250, 190, 60)), (380, 480, 70, (80, 170, 120)),
                         (120, 560, 40, (150, 90, 200)), (520, 380, 35, (240, 120, 160))]:
        d.ellipse([x - r, y - r, x + r, y + r * 1.1], fill=c)
        d.polygon([(x - r * 0.6, y + r * 0.8), (x + r * 0.6, y + r * 0.8), (x + r * 0.2, y + r * 1.4),
                   (x - r * 0.2, y + r * 1.4)], fill=c)
        d.line([(x, y - r), (x, y + r * 1.1)], fill=(255, 255, 255), width=3)
        d.rectangle([x - r * 0.2, y + r * 1.5, x + r * 0.2, y + r * 1.75], fill=(120, 80, 50))
    montanas(d, 800, 90, (90, 140, 90), 8, 4)
    guardar(img, "foto_globos")


def mesa_madera(img, base=(150, 100, 60)):
    d = ImageDraw.Draw(img)
    gradiente(img, base, lerp(base, (60, 40, 20), 0.5))
    d = ImageDraw.Draw(img)
    for y in range(0, H, 6):
        d.line([(0, y), (W, y + random.randint(-3, 3))], fill=lerp(base, (90, 60, 35), random.random() * 0.6), width=2)
    for y in range(0, H, 160):
        d.line([(0, y), (W, y)], fill=(80, 50, 30), width=3)
    return d


# 8. Pizza
def pizza():
    img = Image.new("RGBA", (W, H))
    d = mesa_madera(img)
    cx, cy, r = 300, 400, 230
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=(215, 150, 70))
    d.ellipse([cx - r + 22, cy - r + 22, cx + r - 22, cy + r - 22], fill=(210, 60, 40))
    rnd = random.Random(8)
    for _ in range(40):
        a, rr = rnd.random() * 6.28, rnd.random() * (r - 50)
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.ellipse([x - 22, y - 16, x + 22, y + 16], fill=(250, 235, 190))
    for _ in range(14):
        a, rr = rnd.random() * 6.28, rnd.random() * (r - 60)
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.ellipse([x - 14, y - 14, x + 14, y + 14], fill=(160, 40, 40))
    for _ in range(12):
        a, rr = rnd.random() * 6.28, rnd.random() * (r - 60)
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.ellipse([x - 9, y - 5, x + 9, y + 5], fill=(40, 120, 50))
    for k in range(4):
        a = k * math.pi / 4
        d.line([(cx - r * math.cos(a), cy - r * math.sin(a)), (cx + r * math.cos(a), cy + r * math.sin(a))],
               fill=(190, 120, 60), width=3)
    guardar(img, "foto_pizza")


# 9. Ensalada
def ensalada():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (235, 235, 230), (210, 210, 205))
    d = ImageDraw.Draw(img)
    cx, cy = 300, 400
    d.ellipse([cx - 250, cy - 250, cx + 250, cy + 250], fill=(250, 250, 250), outline=(220, 220, 220), width=6)
    rnd = random.Random(9)
    for _ in range(70):
        a, rr = rnd.random() * 6.28, rnd.random() * 190
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.ellipse([x - 30, y - 18, x + 30, y + 18], fill=rnd.choice([(90, 160, 60), (120, 190, 70), (60, 130, 50)]))
    for _ in range(14):
        a, rr = rnd.random() * 6.28, rnd.random() * 170
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.ellipse([x - 16, y - 16, x + 16, y + 16], fill=(220, 50, 50))
    for _ in range(10):
        a, rr = rnd.random() * 6.28, rnd.random() * 170
        x, y = cx + rr * math.cos(a), cy + rr * math.sin(a)
        d.rectangle([x - 12, y - 12, x + 12, y + 12], fill=(250, 240, 200))
    d.rounded_rectangle([480, 620, 500, 790], 8, fill=(180, 180, 185))
    guardar(img, "foto_ensalada")


# 10. Hamburguesa
def hamburguesa():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (60, 50, 50), (25, 20, 20))
    d = ImageDraw.Draw(img)
    d.ellipse([60, 610, 540, 700], fill=(90, 70, 60))
    d.chord([110, 260, 490, 560], 180, 360, fill=(210, 140, 60))
    for k in range(18):
        x = 160 + (k * 53) % 280
        y = 300 + (k * 37) % 80
        d.ellipse([x, y, x + 10, y + 6], fill=(250, 235, 200))
    d.polygon([(100, 420), (500, 420), (520, 445), (80, 445)], fill=(80, 170, 60))
    d.rectangle([110, 440, 490, 470], fill=(230, 60, 50))
    d.polygon([(100, 470), (500, 470), (530, 500), (70, 500)], fill=(250, 200, 60))
    d.rounded_rectangle([105, 495, 495, 560], 25, fill=(100, 55, 35))
    d.rounded_rectangle([110, 560, 490, 630], 30, fill=(200, 130, 60))
    guardar(img, "foto_hamburguesa")


# 11. Cafe
def cafe():
    img = Image.new("RGBA", (W, H))
    d = mesa_madera(img, (180, 140, 100))
    d.ellipse([90, 220, 510, 640], fill=(245, 245, 240))
    d.ellipse([150, 280, 450, 580], fill=(255, 255, 255), outline=(220, 220, 220), width=5)
    d.ellipse([180, 310, 420, 550], fill=(110, 65, 35))
    d.ellipse([230, 360, 370, 500], fill=(200, 150, 100))
    d.ellipse([270, 400, 330, 460], fill=(110, 65, 35))
    d.rounded_rectangle([440, 400, 520, 440], 20, fill=(255, 255, 255))
    guardar(img, "foto_cafe")


# 12. Gato
def gato():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (235, 225, 215), (200, 190, 185))
    d = ImageDraw.Draw(img)
    pelaje, oscuro = (200, 180, 160), (150, 130, 115)
    d.ellipse([110, 520, 490, 900], fill=pelaje)
    d.polygon([(140, 170), (250, 300), (130, 340)], fill=pelaje)
    d.polygon([(460, 170), (350, 300), (470, 340)], fill=pelaje)
    d.polygon([(155, 200), (230, 300), (148, 320)], fill=(230, 170, 170))
    d.polygon([(445, 200), (370, 300), (452, 320)], fill=(230, 170, 170))
    d.ellipse([110, 230, 490, 600], fill=pelaje)
    d.ellipse([230, 230, 370, 330], fill=oscuro)
    d.ellipse([190, 360, 280, 450], fill=(40, 40, 30))
    d.ellipse([320, 360, 410, 450], fill=(40, 40, 30))
    d.ellipse([215, 375, 245, 405], fill=(255, 255, 255))
    d.ellipse([345, 375, 375, 405], fill=(255, 255, 255))
    d.polygon([(285, 480), (315, 480), (300, 498)], fill=(220, 140, 140))
    d.ellipse([230, 490, 370, 570], fill=(245, 240, 230))
    d.line([(300, 498), (300, 515)], fill=(120, 90, 80), width=3)
    for dy in (-10, 5, 20):
        d.line([(240, 510), (110, 500 + dy)], fill=(250, 250, 250), width=2)
        d.line([(360, 510), (490, 500 + dy)], fill=(250, 250, 250), width=2)
    guardar(img, "foto_gato")


# 13. Flores
def flores():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (170, 210, 250), (230, 240, 250), 0, 380)
    gradiente(img, (110, 170, 80), (50, 110, 50), 380, H)
    d = ImageDraw.Draw(img)
    rnd = random.Random(13)
    for i in range(160):
        y = rnd.randint(390, H)
        x = rnd.randint(0, W)
        r = 4 + (y - 380) / 30
        c = rnd.choice([(240, 80, 120), (250, 200, 60), (250, 250, 250), (200, 100, 220), (250, 130, 60)])
        d.line([(x, y), (x, y + r * 2)], fill=(40, 100, 40), width=2)
        d.ellipse([x - r, y - r, x + r, y + r], fill=c)
        d.ellipse([x - r / 3, y - r / 3, x + r / 3, y + r / 3], fill=(250, 220, 90))
    guardar(img, "foto_flores")


# 14. Isla tropical (vista aerea)
def isla():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (30, 120, 170), (40, 170, 190))
    d = ImageDraw.Draw(img)
    d.ellipse([90, 220, 520, 640], fill=(90, 200, 200))
    d.ellipse([140, 270, 470, 590], fill=(240, 225, 170))
    d.ellipse([180, 300, 440, 550], fill=(60, 140, 70))
    rnd = random.Random(14)
    for _ in range(60):
        x, y = rnd.randint(200, 420), rnd.randint(320, 530)
        d.ellipse([x - 14, y - 14, x + 14, y + 14], fill=rnd.choice([(40, 110, 50), (80, 160, 80)]))
    d.polygon([(470, 120), (520, 120), (530, 135), (460, 135)], fill=(250, 250, 250))
    guardar(img, "foto_isla")


# 15. Carretera
def carretera():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (150, 200, 240), (230, 235, 240), 0, 360)
    gradiente(img, (150, 170, 110), (100, 130, 70), 360, H)
    d = ImageDraw.Draw(img)
    montanas(d, 370, 90, (130, 150, 170), 15, 4)
    d.polygon([(290, 360), (310, 360), (560, H), (40, H)], fill=(70, 70, 75))
    for k in range(10):
        t0, t1 = (k / 10) ** 2, ((k + 0.5) / 10) ** 2
        y0, y1 = 360 + (H - 360) * t0, 360 + (H - 360) * t1
        w0, w1 = 1 + 8 * t0, 1 + 8 * t1
        d.polygon([(300 - w0, y0), (300 + w0, y0), (300 + w1, y1), (300 - w1, y1)], fill=(250, 220, 90))
    guardar(img, "foto_carretera")


# 16. Aurora
def aurora():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (10, 20, 40), (20, 50, 70))
    capa = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    d = ImageDraw.Draw(capa)
    for k in range(3):
        for x in range(0, W, 4):
            y = 250 + 80 * math.sin(x / 90 + k) + k * 50
            d.line([(x, y - 160), (x, y)], fill=(60, 230, 150, 50) if k != 1 else (120, 120, 240, 45), width=4)
    img.alpha_composite(capa.filter(ImageFilter.GaussianBlur(10)))
    d = ImageDraw.Draw(img)
    rnd = random.Random(16)
    for _ in range(120):
        x, y = rnd.randrange(W), rnd.randrange(500)
        d.point((x, y), fill=(255, 255, 255))
    montanas(d, 680, 160, (15, 25, 35), 16, 5)
    d.rectangle([0, 680, W, H], fill=(200, 210, 230))
    guardar(img, "foto_aurora")


# 17. Montana nevada
def nieve():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (100, 160, 220), (210, 230, 250))
    d = ImageDraw.Draw(img)
    d.polygon([(-50, 650), (300, 180), (650, 650)], fill=(110, 120, 140))
    d.polygon([(300, 180), (220, 290), (260, 280), (300, 320), (340, 280), (380, 290)], fill=(250, 250, 255))
    d.rectangle([0, 620, W, H], fill=(240, 245, 250))
    rnd = random.Random(17)
    for _ in range(14):
        x = rnd.randint(0, W)
        d.polygon([(x, 560), (x - 30, 660), (x + 30, 660)], fill=(40, 80, 60))
    guardar(img, "foto_nieve")


# 18. Lago al atardecer con reflejo
def lago():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (90, 60, 140), (250, 150, 110), 0, 400)
    gradiente(img, (250, 150, 110), (90, 60, 140), 400, H)
    sol(img, 300, 360, 50, (255, 230, 180), (255, 190, 150))
    d = ImageDraw.Draw(img)
    montanas(d, 410, 120, (50, 40, 70), 18, 5)
    d.rectangle([0, 400, W, H], fill=None)
    reflejo = img.crop((0, 0, W, 400)).transpose(Image.FLIP_TOP_BOTTOM).filter(ImageFilter.GaussianBlur(3))
    img.paste(reflejo, (0, 400))
    d = ImageDraw.Draw(img)
    for y in range(410, H, 10):
        d.line([(0, y), (W, y)], fill=(255, 255, 255, 30), width=1)
    guardar(img, "foto_lago")


# 19. Frutas
def frutas():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (250, 245, 235), (235, 225, 210))
    d = ImageDraw.Draw(img)
    rnd = random.Random(19)
    for _ in range(26):
        x, y = rnd.randint(40, 560), rnd.randint(40, 760)
        tipo = rnd.choice(["naranja", "manzana", "uva", "limon"])
        if tipo == "naranja":
            d.ellipse([x - 45, y - 45, x + 45, y + 45], fill=(245, 150, 40))
        elif tipo == "manzana":
            d.ellipse([x - 42, y - 40, x + 42, y + 42], fill=(200, 40, 50))
            d.line([(x, y - 40), (x + 6, y - 58)], fill=(90, 60, 30), width=4)
        elif tipo == "limon":
            d.ellipse([x - 40, y - 28, x + 40, y + 28], fill=(240, 220, 60))
        else:
            for k in range(7):
                d.ellipse([x - 12 + (k % 3) * 14, y + (k // 3) * 14, x + 6 + (k % 3) * 14, y + 18 + (k // 3) * 14],
                          fill=(110, 50, 120))
    guardar(img, "foto_frutas")


# 20. Edificios desde abajo
def edificios():
    img = Image.new("RGBA", (W, H))
    gradiente(img, (150, 200, 250), (210, 230, 250))
    d = ImageDraw.Draw(img)
    cx, cy = 300, 380
    for (a0, a1, c) in [(200, 250, (40, 80, 140)), (290, 340, (60, 110, 170)), (100, 150, (30, 60, 110)),
                        (20, 60, (70, 120, 180))]:
        p = [(cx, cy)]
        for a in (a0, a1):
            r = math.radians(a)
            p.append((cx + 900 * math.cos(r), cy + 900 * math.sin(r)))
        d.polygon(p, fill=c)
        for k in range(1, 18):
            t = k / 18
            r0, r1 = math.radians(a0), math.radians(a1)
            d.line([(cx + 900 * t * math.cos(r0), cy + 900 * t * math.sin(r0)),
                    (cx + 900 * t * math.cos(r1), cy + 900 * t * math.sin(r1))], fill=(180, 210, 240), width=2)
    guardar(img, "foto_edificios")


for f in [ciudad, montanas_lago, playa, desierto, bosque, noche, globos, pizza, ensalada, hamburguesa, cafe, gato,
          flores, isla, carretera, aurora, nieve, lago, frutas, edificios]:
    f()
print("ok", len(list(OUT.glob("*.jpg"))))
