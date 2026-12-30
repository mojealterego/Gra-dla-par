#!/usr/bin/env python3
# Punkt 125 (audyt/sklep): grafiki Prestige aktualne na 27.12.2026 —
# 113 gier w bibliotece, plany Free/Basic/Pro/Ultra/Max, THE DATING GAME.
# Generowane programowo (PIL), tokeny PrestigeDesign. Ramki screenshotów
# to MAKIETY paneli (nie prawdziwe zrzuty) — przed publikacją podmienić
# prawdziwymi zrzutami z urządzenia, patrz docs/STORE_CHECKLIST_125.md.
from PIL import Image, ImageDraw, ImageFont
import math, os

OUT = os.path.dirname(os.path.abspath(__file__))
BG = (13, 6, 20); BG_MID = (27, 11, 38); GLOW = (46, 18, 61)
SURFACE = (33, 16, 46); RAISED = (43, 23, 56); SUNKEN = (21, 10, 32)
GOLD = (227, 194, 122); GOLD_BRIGHT = (242, 212, 146); GOLD_DEEP = (185, 138, 62)
ROSE = (240, 180, 192); IVORY = (247, 239, 227); MUTED = (216, 199, 217)
FAINT = (191, 169, 194); DIVIDER = (74, 51, 80); ON_GOLD = (36, 18, 3)
SERIF = "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"
SERIF_R = "/usr/share/fonts/truetype/dejavu/DejaVuSerif.ttf"
SANS = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
SANS_B = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"

def font(path, size): return ImageFont.truetype(path, size)

def gradient(w, h, top=BG, mid=BG_MID, bottom=BG):
    img = Image.new("RGB", (w, h), top)
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(h - 1, 1)
        if t < 0.5:
            k = t * 2; c = tuple(int(top[i] + (mid[i]-top[i])*k) for i in range(3))
        else:
            k = (t-0.5)*2; c = tuple(int(mid[i] + (bottom[i]-mid[i])*k) for i in range(3))
        d.line([(0, y), (w, y)], fill=c)
    # poświata środka
    glow = Image.new("RGB", (w, h), (0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([-w*0.2, h*0.15, w*1.2, h*0.95], fill=(28, 10, 36))
    from PIL import ImageFilter
    glow = glow.filter(ImageFilter.GaussianBlur(w//8))
    from PIL import ImageChops
    return ImageChops.add(img, glow)

def center(d, cx, y, text, f, fill, spacing=0):
    if spacing:
        widths = [d.textlength(ch, font=f) for ch in text]
        total = sum(widths) + spacing * (len(text)-1)
        x = cx - total/2
        for ch, wd in zip(text, widths):
            d.text((x, y), ch, font=f, fill=fill); x += wd + spacing
        return y + f.size
    d.text((cx, y), text, font=f, fill=fill, anchor="ma")
    return y + f.size

def ornament(d, cx, y, half=90):
    d.line([(cx-half, y), (cx-16, y)], fill=GOLD_DEEP, width=2)
    d.line([(cx+16, y), (cx+half, y)], fill=GOLD_DEEP, width=2)
    d.polygon([(cx, y-8), (cx+8, y), (cx, y+8), (cx-8, y)], fill=GOLD)

def heart(d, cx, cy, size, fill):
    # serce z dwóch kół i trójkąta (bez emoji/fontowych glifów)
    r = size * 0.30
    d.ellipse([cx-r*2, cy-r*1.4, cx, cy+r*0.6], fill=fill)
    d.ellipse([cx, cy-r*1.4, cx+r*2, cy+r*0.6], fill=fill)
    d.polygon([(cx-r*1.92, cy-r*0.55), (cx+r*1.92, cy-r*0.55), (cx, cy+size*0.72)], fill=fill)

def double_frame(d, w, h, inset=26, gap=12):
    d.rectangle([inset, inset, w-inset, h-inset], outline=GOLD_DEEP, width=2)
    d.rectangle([inset+gap, inset+gap, w-inset-gap, h-inset-gap], outline=DIVIDER, width=1)

def monogram(d, cx, cy, size):
    # złoty kwadrat z monogramem maison (jak splash PremiumFlipCard)
    half = size//2
    d.rounded_rectangle([cx-half, cy-half, cx+half, cy+half], radius=size//6,
                        fill=GOLD, outline=GOLD_BRIGHT, width=3)
    d.text((cx, cy), "G", font=font(SERIF, int(size*0.62)), fill=ON_GOLD, anchor="mm")

# ---------- ikona 512 ----------
def icon():
    img = gradient(512, 512)
    d = ImageDraw.Draw(img)
    double_frame(d, 512, 512, inset=22, gap=10)
    # pierścień + dwa serca
    d.ellipse([86, 86, 426, 426], outline=GOLD, width=7)
    d.ellipse([104, 104, 408, 408], outline=GOLD_DEEP, width=2)
    heart(d, 216, 238, 118, ROSE)
    heart(d, 308, 262, 96, GOLD)
    ornament(d, 256, 402, half=70)
    img.save(os.path.join(OUT, "icon-512.png"))

# ---------- feature graphic 1024x500 ----------
def feature(lang):
    img = gradient(1024, 500)
    d = ImageDraw.Draw(img)
    double_frame(d, 1024, 500, inset=20, gap=10)
    monogram(d, 150, 250, 150)
    x = 600
    center(d, x, 74, "◆  18+  ◆", font(SANS_B, 25), GOLD, spacing=6)
    center(d, x, 118, "Gra dla Par", font(SERIF, 76), IVORY)
    ornament(d, x, 222, half=130)
    sub = ("113 gier na wspólny wieczór" if lang == "pl"
           else "113 games for an evening together")
    center(d, x, 248, sub, font(SERIF_R, 37), ROSE)
    sub2 = ("THE DATING GAME • plany Free–Max" if lang == "pl"
            else "THE DATING GAME • Free–Max plans")
    center(d, x, 306, sub2, font(SANS, 27), MUTED)
    # plakietki planów
    plans = ["Free", "Basic", "Pro", "Ultra", "Max"]
    f = font(SANS_B, 24)
    widths = [d.textlength(p, font=f) + 36 for p in plans]
    total = sum(widths) + 14*(len(plans)-1)
    px = x - total/2
    for p, wd in zip(plans, widths):
        d.rounded_rectangle([px, 372, px+wd, 422], radius=25,
                            fill=SURFACE, outline=GOLD_DEEP, width=2)
        d.text((px+wd/2, 397), p, font=f, fill=GOLD_BRIGHT, anchor="mm")
        px += wd + 14
    img.save(os.path.join(OUT, f"feature-graphic-1024x500-{lang}.png"))

# ---------- ramki screenshotów 1080x1920 (makiety) ----------
def panel(d, x, y, w, h, title=None):
    d.rounded_rectangle([x, y, x+w, y+h], radius=28, fill=SURFACE,
                        outline=DIVIDER, width=2)
    if title:
        d.text((x+36, y+28), title, font=font(SANS_B, 30), fill=GOLD)
    return y + (84 if title else 30)

def chip_row(d, x, y, labels, selected=0):
    f = font(SANS_B, 27); px = x
    for i, label in enumerate(labels):
        wd = d.textlength(label, font=f) + 44
        fill = (90, 37, 69) if i == selected else SUNKEN
        d.rounded_rectangle([px, y, px+wd, y+62], radius=31, fill=fill,
                            outline=GOLD if i == selected else DIVIDER, width=2)
        d.text((px+wd/2, y+31), label, font=f,
               fill=IVORY if i == selected else MUTED, anchor="mm")
        px += wd + 16
    return y + 62

def button(d, x, y, w, label, gold=True):
    d.rounded_rectangle([x, y, x+w, y+84], radius=24,
                        fill=GOLD if gold else SURFACE,
                        outline=GOLD_BRIGHT if gold else GOLD_DEEP, width=2)
    d.text((x+w/2, y+42), label, font=font(SANS_B, 32),
           fill=ON_GOLD if gold else GOLD_BRIGHT, anchor="mm")
    return y + 84

def wrap(d, text, f, maxw):
    words, lines, cur = text.split(), [], ""
    for w_ in words:
        trial = (cur + " " + w_).strip()
        if d.textlength(trial, font=f) <= maxw: cur = trial
        else: lines.append(cur); cur = w_
    if cur: lines.append(cur)
    return lines

def frame(lang, idx, headline, sub, draw_body):
    img = gradient(1080, 1920)
    d = ImageDraw.Draw(img)
    double_frame(d, 1080, 1920, inset=24, gap=11)
    center(d, 540, 70, "GRA DLA PAR", font(SANS_B, 30), GOLD, spacing=10)
    y = 140
    for line in wrap(d, headline, font(SERIF, 62), 880):
        y = center(d, 540, y, line, font(SERIF, 62), IVORY) + 8
    ornament(d, 540, y + 22, half=110)
    y += 56
    for line in wrap(d, sub, font(SANS, 33), 860):
        y = center(d, 540, y, line, font(SANS, 33), ROSE) + 6
    draw_body(d, y + 46)
    center(d, 540, 1818, "18+  •  " + ("makieta — zrzut z urządzenia przed publikacją"
           if lang == "pl" else "mockup — device screenshot before release"),
           font(SANS, 24), FAINT)
    img.save(os.path.join(OUT, f"screenshot-frame-{idx}-1080x1920-{lang}.png"))

def body_library(lang):
    def draw(d, y):
        y = panel(d, 90, y, 900, 300,
                  "BIBLIOTEKA GIER" if lang == "pl" else "GAME LIBRARY")
        d.text((126, y), "113 " + ("gier • 70 autorskich opracowań z PDF-ów"
               if lang == "pl" else "games • 70 authored PDF editions"),
               font=font(SANS, 31), fill=MUTED)
        chip_row(d, 126, y+64, ["Soft", "Spicy", "Discovery"], selected=1)
        y += 230
        games = ([("Kampania Sekretów", "Spicy • ok. 20 min"),
                  ("Most Zrozumienia", "Soft • ok. 20 min"),
                  ("Koło Namiętności", "Spicy • ok. 15 min"),
                  ("Aksamitna Sieć dla Dwojga", "Soft • ok. 25 min")]
                 if lang == "pl" else
                 [("Campaign of Secrets", "Spicy • approx. 20 min"),
                  ("Bridge of Understanding", "Soft • approx. 20 min"),
                  ("Wheel of Passion", "Spicy • approx. 15 min"),
                  ("Velvet Lattice for Two", "Soft • approx. 25 min")])
        for title, meta in games:
            yy = panel(d, 90, y, 900, 150)
            d.text((126, yy), title, font=font(SERIF, 38), fill=IVORY)
            d.text((126, yy+56), meta, font=font(SANS, 28), fill=ROSE)
            y += 176
        button(d, 90, y+8, 900, "Losuj grę" if lang == "pl" else "Draw a game")
    return draw

def body_card(lang):
    def draw(d, y):
        monogram(d, 540, y+90, 150)
        y += 220
        yy = panel(d, 90, y, 900, 520)
        center(d, 540, yy+6, "◆ THE DATING GAME ◆", font(SANS_B, 30), GOLD, spacing=4)
        center(d, 540, yy+74, "CÉLESTE", font(SERIF, 54), IVORY)
        text = ("Concierge zbiera oczekiwania i granice. "
                "Czat dopiero po zgodzie obojga, pierwsze spotkanie w miejscu publicznym."
                if lang == "pl" else
                "The concierge gathers expectations and boundaries. "
                "Chat only after both agree; first meeting in a public place.")
        ty = yy + 170
        for line in wrap(d, text, font(SANS, 33), 780):
            ty = center(d, 540, ty, line, font(SANS, 33), MUTED) + 8
        chip_row(d, 250, yy+372, ["Coffee", "Date", "Intimate Date"], selected=1)
        y += 570
        button(d, 90, y, 900, "Zacznij rozmowę" if lang == "pl" else "Start the conversation")
        button(d, 90, y+108, 900, "Pomiń • bez kary" if lang == "pl" else "Skip • no penalty",
               gold=False)
    return draw

def body_plans(lang):
    def draw(d, y):
        plans = [("Free", "0 zł" if lang == "pl" else "0 PLN", True),
                 ("Basic", "9,99 zł" if lang == "pl" else "9.99 PLN", False),
                 ("Pro", "19,99 zł" if lang == "pl" else "19.99 PLN", False),
                 ("Ultra", "34,99 zł" if lang == "pl" else "34.99 PLN", False),
                 ("Max", "54,99 zł" if lang == "pl" else "54.99 PLN", False)]
        for name, price, current in plans:
            yy = panel(d, 90, y, 900, 168)
            d.text((126, yy+8), name, font=font(SERIF, 44),
                   fill=GOLD_BRIGHT if current else IVORY)
            d.text((954, yy+16), price, font=font(SANS_B, 34), fill=ROSE, anchor="ra")
            note = (("Twój plan • pełna gra offline" if current else "cena proponowana")
                    if lang == "pl" else
                    ("Your plan • complete offline game" if current else "proposed price"))
            d.text((126, yy+78), note, font=font(SANS, 28), fill=MUTED)
            y += 194
        center(d, 540, y+16,
               "Ceny ostateczne pokaże Google Play" if lang == "pl"
               else "Final prices shown by Google Play",
               font(SANS, 28), FAINT)
    return draw

def body_board(lang):
    def draw(d, y):
        yy = panel(d, 90, y, 900, 760,
                   "PODRÓŻ WE DWOJE" if lang == "pl" else "JOURNEY FOR TWO")
        # plansza 5x6
        cell, gap, x0, y0 = 150, 14, 126, yy+10
        jewel = [(110,46,76),(62,53,112),(138,74,83),(142,106,47),
                 (46,92,70),(92,61,102),(138,84,104),(85,72,138)]
        for row in range(6):
            for col in range(5):
                idx = row*5 + (col if row % 2 == 0 else 4-col)
                x = x0 + col*(cell+gap); yv = y0 + row*(cell+gap)
                fill = (46,92,70) if idx == 0 else (142,106,47) if idx == 29 \
                    else jewel[idx % len(jewel)]
                d.rounded_rectangle([x, yv, x+cell, yv+cell], radius=18,
                                    fill=fill, outline=DIVIDER, width=2)
                d.text((x+cell/2, yv+cell/2), str(idx+1),
                       font=font(SANS_B, 34), fill=IVORY, anchor="mm")
        heart(d, x0+cell+gap+cell/2, y0+cell/2, 62, ROSE)
        heart(d, x0+3*(cell+gap)+cell/2, y0+2*(cell+gap)+cell/2, 62, GOLD)
        y += 810
        button(d, 90, y, 900, "Rzuć kostką" if lang == "pl" else "Roll the dice")
    return draw

if __name__ == "__main__":
    icon()
    for lang in ("pl", "en"):
        feature(lang)
        if lang == "pl":
            frame(lang, 1, "113 gier na wspólny wieczór",
                  "Biblioteka, klasyki i autorskie opracowania — PL i EN",
                  body_library(lang))
            frame(lang, 2, "Plansze, karty i koło",
                  "Podróż we Dwoje, Chińczyk, Koło Namiętności i więcej",
                  body_board(lang))
            frame(lang, 3, "THE DATING GAME",
                  "CÉLESTE, zgoda obojga i bezpieczny czat",
                  body_card(lang))
            frame(lang, 4, "Plany Free–Max",
                  "Free to pełna gra offline, bez konta i limitu czasu",
                  body_plans(lang))
        else:
            frame(lang, 1, "113 games for an evening together",
                  "Library, classics and authored editions — PL and EN",
                  body_library(lang))
            frame(lang, 2, "Boards, cards and the wheel",
                  "Journey for Two, Ludo, Wheel of Passion and more",
                  body_board(lang))
            frame(lang, 3, "THE DATING GAME",
                  "CÉLESTE, mutual consent and safe chat",
                  body_card(lang))
            frame(lang, 4, "Free–Max plans",
                  "Free is a complete offline game, no account, no time limit",
                  body_plans(lang))
    print("OK", sorted(f for f in os.listdir(OUT) if f.endswith(".png")))
