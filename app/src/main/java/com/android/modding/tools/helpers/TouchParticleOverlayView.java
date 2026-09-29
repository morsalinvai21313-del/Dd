package com.android.modding.tools.helpers;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * High-performance canvas-based particle burst overlay.
 * Features ultra-dense, refined mini-particles with 15 styles + None.
 */
public class TouchParticleOverlayView extends View {

    public static final int STYLE_NONE = 0;
    public static final int STYLE_GOLDEN_STARS = 1;
    public static final int STYLE_NEON_SPHERES = 2;
    public static final int STYLE_MAGIC_FAIRY_DUST = 3;
    public static final int STYLE_FIRE_EMBERS = 4;
    public static final int STYLE_FLOATING_HEARTS = 5;
    public static final int STYLE_RAINBOW_BUBBLES = 6;
    public static final int STYLE_ELECTRIC_SPARKS = 7;
    public static final int STYLE_COSMIC_GALAXY = 8;
    public static final int STYLE_WATER_SPLASH = 9;
    public static final int STYLE_SPARKLING_CRYSTALS = 10;
    public static final int STYLE_CYBER_MATRIX = 11;
    public static final int STYLE_SAKURA_PETALS = 12;
    public static final int STYLE_FROZEN_ICE = 13;
    public static final int STYLE_STARLIGHT_NOVA = 14;
    public static final int STYLE_NEON_LASERS = 15;

    public static final String[] STYLE_NAMES = {
            "None / বন্ধ (Normal)",
            "⭐ Golden Sparkles (সোনার তারা)",
            "🔮 Neon Spheres (নিয়ন গ্লো কণা)",
            "✨ Magic Fairy Dust (ম্যাজিক ডাস্ট)",
            "🔥 Fire & Embers (জ্বলন্ত অগ্নিকণা)",
            "💖 Romantic Hearts (লাভ হার্ট কণা)",
            "🫧 Rainbow Bubbles (রঙিন বুদ্বুদ)",
            "⚡ Electric Sparks (বজ্র বিদ্যুৎ কণা)",
            "🌌 Cosmic Galaxy (মহাজাগতিক গ্যালাক্সি)",
            "💧 Water Splash (জলবিন্দু স্প্ল্যাশ)",
            "💎 Sparkling Crystals (হীরক ক্রিস্টাল)",
            "💻 Cyber Matrix Rain (সাইবার ম্যাট্রিক্স কণা)",
            "🌸 Sakura Blossom Petals (চেরি ব্লসম পাপড়ি)",
            "❄️ Frozen Ice Shards (হিমায়িত বরফ স্ফটিক)",
            "💫 Starlight Supernova (নক্ষত্র সুপারনোভা)",
            "🔴 Neon Laser Sparks (নিয়ন লেজার স্পার্ক)"
    };

    private static class Particle {
        float x, y;
        float vx, vy;
        float size;
        float maxSize;
        int color;
        float alpha;
        long birthTime;
        long lifeMs;
        float rotation;
        float rotSpeed;
        int shapeType; // 0=circle, 1=star, 2=heart, 3=spark, 4=diamond, 5=ring, 6=matrix_dash, 7=petal
    }

    private final List<Particle> particles = new ArrayList<>(250);
    private final List<Particle> pool = new ArrayList<>(250);
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Random random = new Random();
    private int currentStyle = STYLE_GOLDEN_STARS;

    public TouchParticleOverlayView(Context context) {
        super(context);
        init();
    }

    public TouchParticleOverlayView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        setWillNotDraw(false);
        paint.setStyle(Paint.Style.FILL);
    }

    public void setStyle(int style) {
        this.currentStyle = Math.max(0, Math.min(style, STYLE_NAMES.length - 1));
    }

    public int getStyle() {
        return currentStyle;
    }

    /**
     * Spawns an ultra-dense burst of refined mini-particles radiating from touch point (x, y).
     */
    public void spawnBurst(float x, float y) {
        if (currentStyle == STYLE_NONE) return;

        // Denser particle count: 52 to 74 particles per touch tap
        int count = 52 + random.nextInt(23);
        long now = SystemClock.uptimeMillis();

        for (int i = 0; i < count; i++) {
            Particle p = obtainParticle();
            p.x = x;
            p.y = y;
            p.birthTime = now;
            p.lifeMs = 380 + random.nextInt(320);
            p.rotation = random.nextFloat() * 360f;
            p.rotSpeed = (random.nextFloat() - 0.5f) * 16f;

            double angle = random.nextDouble() * 2.0 * Math.PI;
            float speed = 2.5f + random.nextFloat() * 10f;
            p.vx = (float) (Math.cos(angle) * speed);
            p.vy = (float) (Math.sin(angle) * speed);

            configureParticleForStyle(p);
            particles.add(p);
        }

        postInvalidateOnAnimation();
    }

    private void configureParticleForStyle(Particle p) {
        switch (currentStyle) {
            case STYLE_GOLDEN_STARS:
                p.shapeType = random.nextInt(3) == 0 ? 1 : 0;
                p.maxSize = 4.5f + random.nextFloat() * 6.5f;
                p.color = random.nextBoolean() ? 0xFFFFD700 : (random.nextBoolean() ? 0xFFFFF176 : 0xFFFFB300);
                p.vy -= 1.8f;
                break;

            case STYLE_NEON_SPHERES:
                p.shapeType = 0;
                p.maxSize = 4.0f + random.nextFloat() * 6.0f;
                int[] neonCols = {0xFF00E5FF, 0xFFE040FB, 0xFF00E676, 0xFFFF007F, 0xFFFFD600};
                p.color = neonCols[random.nextInt(neonCols.length)];
                break;

            case STYLE_MAGIC_FAIRY_DUST:
                p.shapeType = random.nextInt(3) == 0 ? 1 : 0;
                p.maxSize = 3.5f + random.nextFloat() * 5.5f;
                int[] magicCols = {0xFFB388FF, 0xFF80D8FF, 0xFFFF80AB, 0xFFEA80FC, 0xFFFFFFFF, 0xFF00E5FF};
                p.color = magicCols[random.nextInt(magicCols.length)];
                p.vy -= 1.2f;
                break;

            case STYLE_FIRE_EMBERS:
                p.shapeType = 0;
                p.maxSize = 3.8f + random.nextFloat() * 6.2f;
                int[] fireCols = {0xFFFF3D00, 0xFFFF9100, 0xFFFFD600, 0xFFFF1744, 0xFFFF6D00};
                p.color = fireCols[random.nextInt(fireCols.length)];
                p.vy -= 4.5f + random.nextFloat() * 3.5f;
                p.vx *= 0.65f;
                break;

            case STYLE_FLOATING_HEARTS:
                p.shapeType = 2; // Heart
                p.maxSize = 6.0f + random.nextFloat() * 6.5f;
                int[] heartCols = {0xFFFF4081, 0xFFF50057, 0xFFFF80AB, 0xFFFF1744, 0xFFFF80DF};
                p.color = heartCols[random.nextInt(heartCols.length)];
                p.vy -= 2.2f;
                break;

            case STYLE_RAINBOW_BUBBLES:
                p.shapeType = 5; // Ring / bubble
                p.maxSize = 5.0f + random.nextFloat() * 7.5f;
                int[] bubbleCols = {0xCC00E5FF, 0xCC7C4DFF, 0xCC00E676, 0xCCFFD600, 0xCCFF4081, 0xCC00F0FF};
                p.color = bubbleCols[random.nextInt(bubbleCols.length)];
                p.vy -= 1.8f;
                break;

            case STYLE_ELECTRIC_SPARKS:
                p.shapeType = 3; // Sharp spark
                p.maxSize = 4.0f + random.nextFloat() * 6.5f;
                int[] sparkCols = {0xFF00E5FF, 0xFFFFFF00, 0xFFFFFFFF, 0xFF00B0FF, 0xFF00E676};
                p.color = sparkCols[random.nextInt(sparkCols.length)];
                p.vx *= 1.35f;
                p.vy *= 1.35f;
                break;

            case STYLE_COSMIC_GALAXY:
                p.shapeType = random.nextBoolean() ? 1 : 4;
                p.maxSize = 4.2f + random.nextFloat() * 6.2f;
                int[] cosmicCols = {0xFF7C4DFF, 0xFF536DFE, 0xFF69F0AE, 0xFFFF4081, 0xFFFFFFFF, 0xFF00E5FF};
                p.color = cosmicCols[random.nextInt(cosmicCols.length)];
                break;

            case STYLE_WATER_SPLASH:
                p.shapeType = random.nextBoolean() ? 0 : 5;
                p.maxSize = 4.0f + random.nextFloat() * 6.8f;
                int[] waterCols = {0xDD00B0FF, 0xDD40C4FF, 0xDD80D8FF, 0xDDFFFFFF, 0xDD00E5FF};
                p.color = waterCols[random.nextInt(waterCols.length)];
                p.vy += 1.6f;
                break;

            case STYLE_SPARKLING_CRYSTALS:
                p.shapeType = 4; // Diamond
                p.maxSize = 4.8f + random.nextFloat() * 6.8f;
                int[] gemCols = {0xFF00E5FF, 0xFFE040FB, 0xFF00E676, 0xFFFFD700, 0xFFFFFFFF};
                p.color = gemCols[random.nextInt(gemCols.length)];
                break;

            case STYLE_CYBER_MATRIX:
                p.shapeType = 6; // Matrix dash
                p.maxSize = 4.0f + random.nextFloat() * 6.0f;
                int[] matCols = {0xFF00FF66, 0xFF00E5FF, 0xFF39FF14, 0xFFFFFFFF, 0xFF00CC44};
                p.color = matCols[random.nextInt(matCols.length)];
                p.vy += 2.0f + random.nextFloat() * 2f;
                p.vx *= 0.5f;
                break;

            case STYLE_SAKURA_PETALS:
                p.shapeType = 7; // Petal
                p.maxSize = 5.2f + random.nextFloat() * 6.0f;
                int[] petalCols = {0xFFFF80AB, 0xFFFF4081, 0xFFFFB2DD, 0xFFFFE4EC, 0xFFF06292};
                p.color = petalCols[random.nextInt(petalCols.length)];
                p.vy -= 0.5f;
                p.vx += (random.nextFloat() - 0.5f) * 2f;
                break;

            case STYLE_FROZEN_ICE:
                p.shapeType = 4; // Diamond shard
                p.maxSize = 3.8f + random.nextFloat() * 5.8f;
                int[] iceCols = {0xFFE1F5FE, 0xFFB3E5FC, 0xFF81D4FA, 0xFFFFFFFF, 0xFF00E5FF};
                p.color = iceCols[random.nextInt(iceCols.length)];
                p.vy += 0.8f;
                break;

            case STYLE_STARLIGHT_NOVA:
                p.shapeType = random.nextInt(4) == 0 ? 3 : 1;
                p.maxSize = 4.5f + random.nextFloat() * 7.0f;
                int[] novaCols = {0xFFFFEB3B, 0xFF00E5FF, 0xFFFF007F, 0xFFFFFFFF, 0xFF76FF03};
                p.color = novaCols[random.nextInt(novaCols.length)];
                p.vx *= 1.4f;
                p.vy *= 1.4f;
                break;

            case STYLE_NEON_LASERS:
                p.shapeType = 3;
                p.maxSize = 4.0f + random.nextFloat() * 7.5f;
                int[] laserCols = {0xFFFF0055, 0xFF00E5FF, 0xFFFFFF00, 0xFF00FF66};
                p.color = laserCols[random.nextInt(laserCols.length)];
                p.vx *= 1.5f;
                p.vy *= 1.5f;
                break;
        }
        p.size = p.maxSize;
    }

    private Particle obtainParticle() {
        if (!pool.isEmpty()) {
            return pool.remove(pool.size() - 1);
        }
        return new Particle();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (particles.isEmpty()) return;

        long now = SystemClock.uptimeMillis();
        for (int i = particles.size() - 1; i >= 0; i--) {
            Particle p = particles.get(i);
            long age = now - p.birthTime;
            if (age >= p.lifeMs) {
                particles.remove(i);
                pool.add(p);
                continue;
            }

            float progress = (float) age / (float) p.lifeMs;
            p.alpha = 1.0f - progress;
            p.size = p.maxSize * (1.0f - (progress * 0.40f));

            // Physics update
            p.x += p.vx;
            p.y += p.vy;
            p.vx *= 0.95f;
            p.vy *= 0.95f;
            if (currentStyle == STYLE_WATER_SPLASH || currentStyle == STYLE_CYBER_MATRIX) {
                p.vy += 0.45f;
            } else if (currentStyle == STYLE_FIRE_EMBERS) {
                p.vy -= 0.30f;
            } else if (currentStyle == STYLE_SAKURA_PETALS) {
                p.vx += (float) Math.sin((age / 80.0)) * 0.4f;
                p.vy += 0.15f;
            }
            p.rotation += p.rotSpeed;

            int alphaInt = Math.max(0, Math.min(255, (int) (p.alpha * 255)));
            int col = (p.color & 0x00FFFFFF) | (alphaInt << 24);
            paint.setColor(col);

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rotation);

            switch (p.shapeType) {
                case 1: // Star
                    drawStar(canvas, p.size);
                    break;
                case 2: // Heart
                    drawHeart(canvas, p.size);
                    break;
                case 3: // Electric spark
                    drawSpark(canvas, p.size);
                    break;
                case 4: // Diamond
                    drawDiamond(canvas, p.size);
                    break;
                case 5: // Ring / Bubble
                    paint.setStyle(Paint.Style.STROKE);
                    paint.setStrokeWidth(Math.max(1.5f, p.size * 0.22f));
                    canvas.drawCircle(0, 0, p.size, paint);
                    paint.setStyle(Paint.Style.FILL);
                    break;
                case 6: // Matrix dash
                    canvas.drawRect(-p.size * 0.4f, -p.size * 1.5f, p.size * 0.4f, p.size * 1.5f, paint);
                    break;
                case 7: // Sakura Petal
                    drawPetal(canvas, p.size);
                    break;
                case 0: // Circle / Sphere
                default:
                    canvas.drawCircle(0, 0, p.size, paint);
                    break;
            }

            canvas.restore();
        }

        if (!particles.isEmpty()) {
            postInvalidateOnAnimation();
        }
    }

    private void drawStar(Canvas canvas, float radius) {
        path.reset();
        int points = 4;
        float innerRadius = radius * 0.35f;
        for (int i = 0; i < points * 2; i++) {
            float r = (i % 2 == 0) ? radius : innerRadius;
            double angle = i * Math.PI / points;
            float x = (float) (Math.cos(angle) * r);
            float y = (float) (Math.sin(angle) * r);
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawHeart(Canvas canvas, float size) {
        path.reset();
        float s = size * 0.8f;
        path.moveTo(0, s * 0.35f);
        path.cubicTo(-s, -s * 0.6f, -s * 0.8f, -s * 1.2f, 0, -s * 0.6f);
        path.cubicTo(s * 0.8f, -s * 1.2f, s, -s * 0.6f, 0, s * 0.35f);
        canvas.drawPath(path, paint);
    }

    private void drawSpark(Canvas canvas, float size) {
        path.reset();
        path.moveTo(0, -size * 1.5f);
        path.lineTo(size * 0.32f, 0);
        path.lineTo(0, size * 1.5f);
        path.lineTo(-size * 0.32f, 0);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawDiamond(Canvas canvas, float size) {
        path.reset();
        path.moveTo(0, -size);
        path.lineTo(size * 0.75f, 0);
        path.lineTo(0, size);
        path.lineTo(-size * 0.75f, 0);
        path.close();
        canvas.drawPath(path, paint);
    }

    private void drawPetal(Canvas canvas, float size) {
        path.reset();
        path.moveTo(0, -size * 1.2f);
        path.quadTo(size * 0.7f, 0, 0, size * 1.2f);
        path.quadTo(-size * 0.7f, 0, 0, -size * 1.2f);
        path.close();
        canvas.drawPath(path, paint);
    }
}
