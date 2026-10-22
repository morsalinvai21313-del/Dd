import subprocess
import os

os.makedirs("app/src/main/res/drawable", exist_ok=True)

badges = [
    # Dialog Maker
    {
        "filename": "img_dialog_simple_badge.png",
        "bg1": "#0d1b2a", "bg2": "#1b263b",
        "border": "#00E5FF", "accent": "#00FF88",
        "title": "SMALI", "sub": "DIALOG",
        "symbol": "{ ; }"
    },
    {
        "filename": "img_dialog_colorful_badge.png",
        "bg1": "#1a0933", "bg2": "#2d1254",
        "border": "#FF007F", "accent": "#00F0FF",
        "title": "COLOR", "sub": "DIALOG",
        "symbol": "✦ ✦"
    },
    {
        "filename": "img_dialog_profile_badge.png",
        "bg1": "#0a192f", "bg2": "#172a45",
        "border": "#FFD700", "accent": "#00E5FF",
        "title": "USER", "sub": "PROFILE",
        "symbol": "◉"
    },
    {
        "filename": "img_dialog_notice_badge.png",
        "bg1": "#2a1505", "bg2": "#45220a",
        "border": "#FF9100", "accent": "#FFD600",
        "title": "ALERT", "sub": "NOTICE",
        "symbol": "▲ !"
    },
    {
        "filename": "img_dialog_custom_badge.png",
        "bg1": "#150d2a", "bg2": "#281754",
        "border": "#7C4DFF", "accent": "#00E5FF",
        "title": "CUSTOM", "sub": "BUILD",
        "symbol": "⚙ ✎"
    },

    # Code Editor
    {
        "filename": "img_editor_text_badge.png",
        "bg1": "#051d2d", "bg2": "#0a3652",
        "border": "#00E5FF", "accent": "#76FF03",
        "title": "TEXT", "sub": "EDITOR",
        "symbol": "≡ ✎"
    },
    {
        "filename": "img_editor_notepad_badge.png",
        "bg1": "#262005", "bg2": "#473b09",
        "border": "#FFD600", "accent": "#FFAB00",
        "title": "NOTE", "sub": "PAD",
        "symbol": "🗒 ✔"
    },
    {
        "filename": "img_editor_html_badge.png",
        "bg1": "#2d0f05", "bg2": "#541c09",
        "border": "#FF6D00", "accent": "#FF3D00",
        "title": "HTML5", "sub": "STUDIO",
        "symbol": "< / >"
    },
    {
        "filename": "img_editor_xml_badge.png",
        "bg1": "#042416", "bg2": "#09472b",
        "border": "#00E676", "accent": "#1DE9B6",
        "title": "XML", "sub": "LAYOUT",
        "symbol": "< XML >"
    },
    {
        "filename": "img_editor_dex_badge.png",
        "bg1": "#1a0826", "bg2": "#36104f",
        "border": "#D500F9", "accent": "#651FFF",
        "title": "DEX", "sub": "BYTE",
        "symbol": "[ 0101 ]"
    },

    # Tools / Toast Maker
    {
        "filename": "img_toast_simple_badge.png",
        "bg1": "#071a2c", "bg2": "#0f3256",
        "border": "#2979FF", "accent": "#00E5FF",
        "title": "SMALI", "sub": "TOAST",
        "symbol": "💬"
    },
    {
        "filename": "img_toast_base64_badge.png",
        "bg1": "#211a00", "bg2": "#423400",
        "border": "#FFD600", "accent": "#00E5FF",
        "title": "BASE64", "sub": "ENCODE",
        "symbol": "🔒 B64"
    },
    {
        "filename": "img_toast_colorful_badge.png",
        "bg1": "#21002b", "bg2": "#4a0061",
        "border": "#F50057", "accent": "#00E5FF",
        "title": "COLOR", "sub": "TOAST",
        "symbol": "🌈"
    },
    {
        "filename": "img_toast_animated_badge.png",
        "bg1": "#1f003b", "bg2": "#3e0078",
        "border": "#7C4DFF", "accent": "#FF4081",
        "title": "ANIM", "sub": "POPUP",
        "symbol": "⚡ ✦"
    },
    {
        "filename": "img_toast_image_badge.png",
        "bg1": "#002421", "bg2": "#004742",
        "border": "#00BFA5", "accent": "#64FFDA",
        "title": "IMAGE", "sub": "TOAST",
        "symbol": "🖼 📷"
    },

    # Converter
    {
        "filename": "img_convert_java_to_kotlin.png",
        "bg1": "#1e0b00", "bg2": "#3d1700",
        "border": "#FF6D00", "accent": "#7C4DFF",
        "title": "JAVA →", "sub": "KOTLIN",
        "symbol": "☕ ➔ K"
    },
    {
        "filename": "img_convert_kotlin_to_java.png",
        "bg1": "#12002b", "bg2": "#28005e",
        "border": "#7C4DFF", "accent": "#FF6D00",
        "title": "KOTLIN →", "sub": "JAVA",
        "symbol": "K ➔ ☕"
    }
]

font_path = "app/src/main/res/font/comic_neue.ttf"

for b in badges:
    out_path = os.path.join("app/src/main/res/drawable", b["filename"])
    
    # 256x256 image with glowing layered squircle badge
    cmd = [
        "convert",
        "-size", "256x256", "xc:none",
        # Draw outer shadow / glow
        "-fill", "none", "-stroke", b["border"], "-strokewidth", "8",
        "-draw", "roundrectangle 12,12 244,244 48,48",
        # Draw gradient-ish background
        "-fill", b["bg2"], "-stroke", b["accent"], "-strokewidth", "4",
        "-draw", "roundrectangle 18,18 238,238 42,42",
        # Inner glossy highlight
        "-fill", b["bg1"], "-stroke", "none",
        "-draw", "roundrectangle 24,24 232,232 36,36",
        # Inner pill container for symbol
        "-fill", "#0a0d14", "-stroke", b["border"], "-strokewidth", "2",
        "-draw", "roundrectangle 36,38 220,138 24,24",
        # Draw symbol
        "-font", "DejaVu-Sans-Bold", "-pointsize", "34",
        "-fill", b["accent"], "-gravity", "North",
        "-annotate", "+0+62", b["symbol"],
        # Draw Title
        "-font", "DejaVu-Sans-Bold", "-pointsize", "22",
        "-fill", "#FFFFFF", "-gravity", "Center",
        "-annotate", "+0+46", b["title"],
        # Draw Subtitle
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

print("All badges processed!")
