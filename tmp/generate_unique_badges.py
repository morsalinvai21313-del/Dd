import subprocess
import os

new_badges = [
    {
        "filename": "img_advance_xml_badge.png",
        "bg1": "#0b1f17", "bg2": "#134232",
        "border": "#00FF88", "accent": "#00E5FF",
        "title": "ADVANCE", "sub": "LAYOUT",
        "symbol": "❖ XML"
    },
    {
        "filename": "img_import_xml_badge.png",
        "bg1": "#081a2e", "bg2": "#143761",
        "border": "#2979FF", "accent": "#00E5FF",
        "title": "IMPORT", "sub": "PREVIEW",
        "symbol": "📥 👁"
    },
    {
        "filename": "hero_dialog_maker_badge.png",
        "bg1": "#1a0b2e", "bg2": "#381763",
        "border": "#D500F9", "accent": "#00E5FF",
        "title": "DIALOG", "sub": "STUDIO",
        "symbol": "💬 ✦"
    },
    {
        "filename": "hero_code_editor_badge.png",
        "bg1": "#051f2b", "bg2": "#0c3f57",
        "border": "#00E5FF", "accent": "#76FF03",
        "title": "CODE", "sub": "STUDIO",
        "symbol": "{ ; } ✎"
    },
    {
        "filename": "hero_java_tools_badge.png",
        "bg1": "#210d02", "bg2": "#471d05",
        "border": "#FF6D00", "accent": "#FFD600",
        "title": "JAVA", "sub": "SUITE",
        "symbol": "☕ ⚙"
    },
    {
        "filename": "img_converter_code_editor_badge.png",
        "bg1": "#041b29", "bg2": "#0a3a57",
        "border": "#00E5FF", "accent": "#00FF88",
        "title": "PRO CODE", "sub": "EDITOR",
        "symbol": "</> ✎"
    },
    {
        "filename": "img_converter_class_smali_badge.png",
        "bg1": "#1d0a29", "bg2": "#3b1652",
        "border": "#AA00FF", "accent": "#00E5FF",
        "title": "CLASS →", "sub": "SMALI",
        "symbol": "📦 .dex"
    },
    {
        "filename": "img_converter_about_badge.png",
        "bg1": "#141724", "bg2": "#282e47",
        "border": "#FFD700", "accent": "#00E5FF",
        "title": "CONVERTER", "sub": "ABOUT",
        "symbol": "ℹ ★"
    },
    {
        "filename": "img_java_to_smali_badge.png",
        "bg1": "#210f03", "bg2": "#452006",
        "border": "#FF6D00", "accent": "#FFD600",
        "title": "JAVA →", "sub": "SMALI",
        "symbol": "☕ → ⚙"
    },
    {
        "filename": "img_smali_to_java_badge.png",
        "bg1": "#0b1526", "bg2": "#162d52",
        "border": "#2979FF", "accent": "#00FF88",
        "title": "SMALI →", "sub": "JAVA",
        "symbol": "⚙ → ☕"
    },
    {
        "filename": "img_java_tools_about_badge.png",
        "bg1": "#141724", "bg2": "#282e47",
        "border": "#FFAB00", "accent": "#00E5FF",
        "title": "JAVA TOOLS", "sub": "ABOUT",
        "symbol": "ℹ ☕"
    }
]

for b in new_badges:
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

print("All unique badges created successfully!")
