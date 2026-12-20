package pl.creators.totempop;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;

import java.util.Random;

/**
 * Rysuje totem na ekranie po popie. Zastępuje vanillowe renderFloatingItem
 * (to jest wyłączane w GameRendererMixin), dzięki czemu można zmieniać
 * styl, prędkość i rozmiar.
 */
public final class TotemPopAnimator {
    private static final Random RNG = new Random();

    private static ItemStack stack = ItemStack.EMPTY;
    private static long startMs;
    private static boolean active;
    private static TotemAnimation style = TotemAnimation.VANILLA;
    private static float rw, rh;
    private static int dir = 1;

    private TotemPopAnimator() {}

    public static void start(ItemStack item) {
        if (item == null || item.isEmpty()) return;
        stack = item.copy();
        startMs = Util.getMeasuringTimeMs();
        active = true;
        style = TotemAnimation.byName(TotemPopConfig.INSTANCE.animation);
        if (style == TotemAnimation.RANDOM) {
            TotemAnimation[] v = TotemAnimation.values();
            style = v[RNG.nextInt(v.length - 1)]; // bez RANDOM (ostatni)
        }
        rw = RNG.nextFloat() * 2f - 1f;
        rh = RNG.nextFloat() * 2f - 1f;
        dir = RNG.nextBoolean() ? 1 : -1;
    }

    public static long durationMs() {
        return (long) (2000f / Math.max(0.1f, TotemPopConfig.INSTANCE.speed));
    }

    public static boolean isActive() {
        if (active && Util.getMeasuringTimeMs() - startMs > durationMs()) active = false;
        return active;
    }

    public static void render(DrawContext ctx) {
        if (!isActive() || stack.isEmpty()) return;

        float t = MathHelper.clamp((Util.getMeasuringTimeMs() - startMs) / (float) durationMs(), 0f, 1f);
        int w = ctx.getScaledWindowWidth();
        int h = ctx.getScaledWindowHeight();
        float cx = w / 2f, cy = h / 2f;
        float sizeMul = TotemPopConfig.INSTANCE.size / 100f;
        float base = 110f * sizeMul; // rozmiar w pikselach GUI

        float x = cx, y = cy, s = base;
        float rx = 0, ry = 0, rz = 0;

        float in = easeOutBack(clamp01(t / 0.2f));
        float out = t > 0.8f ? 1f - easeInCubic((t - 0.8f) / 0.2f) : 1f;

        switch (style) {
            case VANILLA -> {
                float g = t * t, hh = t * g;
                float j = 10.25f * hh * g - 24.95f * g * g + 25.5f * hh - 13.8f * g + 4.0f * t;
                float k = j * (float) Math.PI;
                float a = MathHelper.abs(MathHelper.sin(k * 2.0f));
                x = cx + rw * (w / 4f) * a;
                y = cy + rh * (h / 4f) * a;
                s = (50f + 175f * MathHelper.sin(k)) * sizeMul;
                ry = 900f * MathHelper.abs(MathHelper.sin(k));
                rx = 6f * MathHelper.cos(t * 8f);
                rz = 6f * MathHelper.cos(t * 8f);
            }
            case SPIN -> {
                s = base * 1.3f * in * out;
                rz = dir * 1080f * easeOutCubic(t);
            }
            case DROP -> {
                float p = clamp01(t / 0.45f);
                y = lerp(-base, cy, easeOutBounce(p));
                if (t > 0.8f) {
                    float q = (t - 0.8f) / 0.2f;
                    y = cy + q * q * (h / 2f + base * 1.2f);
                }
                s = base * 1.2f;
                rz = MathHelper.sin(t * 20f) * 5f * (1f - p);
            }
            case FALL -> {
                s = base * 1.2f * in;
                if (t > 0.3f) {
                    float q = (t - 0.3f) / 0.7f;
                    y = cy - 0.35f * h * q + 1.6f * h * q * q;
                    x = cx + rw * 90f * q;
                    rz = dir * 540f * q;
                }
            }
            case ZOOM -> {
                float p = clamp01(t / 0.25f);
                s = lerp(base * 5f, base * 1.2f, easeOutCubic(p)) * out;
            }
            case SHAKE -> {
                s = base * 1.25f * in * out;
                float amp = (1f - t) * 14f * sizeMul;
                x += MathHelper.sin(t * 120f) * amp;
                y += MathHelper.cos(t * 97f) * amp;
                rz = MathHelper.sin(t * 80f) * 10f * (1f - t);
            }
            case SLIDE -> {
                s = base * 1.2f;
                float from = dir > 0 ? -base : w + base;
                float to = dir > 0 ? w + base : -base;
                if (t < 0.3f) {
                    x = lerp(from, cx, easeOutBack(t / 0.3f));
                } else if (t > 0.75f) {
                    x = lerp(cx, to, easeInCubic((t - 0.75f) / 0.25f));
                }
                rz = MathHelper.sin(t * 12f) * 6f;
            }
            case FLIP -> {
                s = base * 1.3f * in * out;
                ry = dir * 720f * easeInOutCubic(t);
            }
            case PULSE -> {
                float ph = (t * 3f) % 1f;
                float bump = (float) (Math.exp(-sq((ph - 0.10f) / 0.05f)) + 0.6 * Math.exp(-sq((ph - 0.30f) / 0.05f)));
                s = base * (1.1f + 0.3f * bump) * in * out;
            }
            case JUMP -> {
                s = base * 1.2f;
                y = (h + base) - (h / 2f + base) * 4f * t * (1f - t);
                rz = dir * 360f * t;
            }
            default -> {
            }
        }

        if (s <= 0.5f) return;

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(x, y, 0f);
        if (ry != 0f) m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(ry));
        if (rx != 0f) m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(rx));
        if (rz != 0f) m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(rz));
        float k = s / 16f;
        m.scale(k, k, k);
        ctx.drawItem(stack, -8, -8);
        m.pop();
    }

    // ---------- easing ----------
    private static float clamp01(float v) { return MathHelper.clamp(v, 0f, 1f); }
    private static float lerp(float a, float b, float p) { return a + (b - a) * p; }
    private static float sq(float v) { return v * v; }
    private static float easeOutCubic(float x) { float a = 1f - x; return 1f - a * a * a; }
    private static float easeInCubic(float x) { return x * x * x; }
    private static float easeInOutCubic(float x) {
        return x < 0.5f ? 4f * x * x * x : 1f - (float) Math.pow(-2f * x + 2f, 3) / 2f;
    }
    private static float easeOutBack(float x) {
        float c1 = 1.70158f, c3 = c1 + 1f, a = x - 1f;
        return 1f + c3 * a * a * a + c1 * a * a;
    }
    private static float easeOutBounce(float x) {
        float n1 = 7.5625f, d1 = 2.75f;
        if (x < 1f / d1) return n1 * x * x;
        if (x < 2f / d1) { x -= 1.5f / d1; return n1 * x * x + 0.75f; }
        if (x < 2.5f / d1) { x -= 2.25f / d1; return n1 * x * x + 0.9375f; }
        x -= 2.625f / d1;
        return n1 * x * x + 0.984375f;
    }
}
