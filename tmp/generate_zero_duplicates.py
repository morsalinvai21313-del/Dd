import subprocess
import os

badges = [
    {
        "filename": "img_java_tools_j2k_badge.png",
        "bg1": "#240b00", "bg2": "#471800",
        "border": "#FF6D00", "accent": "#00E5FF",
        "title": "JAVA →", "sub": "KOTLIN",
        "symbol": "☕ ➔ K"
    },
    {
        "filename": "img_java_tools_k2j_badge.png",
        "bg1": "#12002b", "bg2": "#2b0066",
        "border": "#7C4DFF", "accent": "#FFD600",
        "title": "KOTLIN →", "sub": "JAVA",
        "symbol": "K ➔ ☕"
    },
    {
        "filename": "hero_qr_generator_badge.png",
        "bg1": "#002126", "bg2": "#004752",
        "border": "#00E5FF", "accent": "#76FF03",
        "title": "QR CODE", "sub": "CREATOR",
        "symbol": "☵ ❖"
    },
    {
        "filename": "img_encrypt_about_badge.png",
        "bg1": "#1c0d29", "bg2": "#381754",
        "border": "#D500F9", "accent": "#00E5FF",
        "title": "ENCRYPT", "sub": "ABOUT",
        "symbol": "🔒 ℹ"
    }
]

for b in badges:
    out_path = os.path.join("app/src/main/res/drawable", b["filename"])
    cmd = [
        "convert",
        "-size", "256x256", "xc:none",
        "-fill", "none", "-stroke", b["border"], "-strokewidth", "8",
        "-draw", "roundrectangle 12,12 244,244 48,48",
        "-fill", b["bg2"], "-stroke", b["accent"], "-strokewidth", "4",
        "-draw", "roundrectangle 18,18 238,238 42,42",
        "-fill", b["bg1"], "-stroke", "none",
        "-draw", "roundrectangle 24,24 232,232 36,36",
        "-fill", "#0a0d14", "-stroke", b["border"], "-strokewidth", "2",
        "-draw", "roundrectangle 36,38 220,138 24,24",
        "-font", "DejaVu-Sans-Bold", "-pointsize", "34",
        "-fill", b["accent"], "-gravity", "North",
        "-annotate", "+0+62", b["symbol"],
        "-font", "DejaVu-Sans-Bold", "-pointsize", "22",
        "-fill", "#FFFFFF", "-gravity", "Center",
        "-annotate", "+0+46", b["title"],
        "-font", "DejaVu-Sans-Bold", "-pointsize", "18",
        "-fill", b["accent"], "-gravity", "Center",
        "-annotate", "+0+74", b["sub"],
        out_path
    ]
    res = subprocess.run(cmd, capture_output=True, text=True)
    if res.returncode != 0:
        print(f"Error on {b['filename']}: {res.stderr}")
    else:
        print(f"Generated {b['filename']}")

print("All 4 duplicate-eliminating badges generated!")
