package com.example.cehpustolovcev;

import android.animation.TimeAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

/**
 * Lekcija Posebni učinki – Glow effect (robni sij).
 * Transparent overlay. Add it above the content in an edge-to-edge FrameLayout. */
public final class EdgeGlowView extends View {
    public enum Effect { MIST, WAVE, ECHO, AURORA }
    public enum Direction { LEFT_TO_RIGHT, RIGHT_TO_LEFT, BOTH_SIDES }

    private static final float TRAVEL_MS = 2_850f;
    private static final float FADE_IN_MS = 145f;
    private static final float FADE_OUT_MS = 380f;
    private static final float GAP_MS = 250f;
    private static final float ARRIVAL_MS = FADE_IN_MS + TRAVEL_MS;
    private static final float ACTIVE_MS = ARRIVAL_MS + FADE_OUT_MS;
    private static final float CYCLE_MS = ACTIVE_MS + GAP_MS;
    private static final float[] BLOOM_STOPS = { 0f, 0.19f, 0.43f, 0.70f, 1f };

    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG);
    private final Path edge = new Path();
    private final PathMeasure route = new PathMeasure();
    private final float[] position = new float[2];
    private final float[] tangent = new float[2];
    private final TimeAnimator clock = new TimeAnimator();

    private Shader bloom;
    private Shader coloredBloom;
    private Shader auroraBloom;
    private Effect effect = Effect.MIST;
    private Direction direction = Direction.LEFT_TO_RIGHT;
    private float routeLength;
    private float elapsed = CYCLE_MS;
    private float speed = 1f;
    private boolean looping;
    private boolean restartOnAttach;

    public EdgeGlowView(Context context) {
        this(context, null);
    }

    public EdgeGlowView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setGlowColor(0xFF57F58B);
        clock.setTimeListener((animator, totalTime, deltaTime) -> advance(deltaTime));
    }

    public void setGlowColor(int color) {
        int opaqueColor = color | 0xFF000000;
        bloom = newBloom(opaqueColor, mix(opaqueColor, Color.WHITE, 0.20f));
        coloredBloom = newBloom(opaqueColor, opaqueColor);

        float[] hsv = new float[3];
        Color.colorToHSV(opaqueColor, hsv);
        hsv[0] = (hsv[0] + 28f) % 360f;
        hsv[1] *= 0.85f;
        int companion = Color.HSVToColor(hsv);
        auroraBloom = newBloom(companion, mix(companion, Color.WHITE, 0.10f));
        invalidate();
    }

    public void setEffect(Effect effect) {
        this.effect = effect;
        invalidate();
    }

    public void setDirection(Direction direction) {
        if (this.direction != direction) {
            this.direction = direction;
            replay();
        }
    }

    public void setSpeed(float multiplier) {
        if (!Float.isFinite(multiplier) || multiplier <= 0f) {
            throw new IllegalArgumentException("Speed must be positive and finite.");
        }
        speed = multiplier;
    }

    public void setLooping(boolean looping) {
        this.looping = looping;
        if (looping && elapsed >= ACTIVE_MS && !clock.isStarted()) {
            replay();
        }
    }

    /** Starts at the selected bottom corner. Call on the main thread. */
    public void replay() {
        clock.cancel();
        if (!isAttachedToWindow()) {
            restartOnAttach = true;
            return;
        }
        if (ValueAnimator.areAnimatorsEnabled()) {
            elapsed = 0f;
            clock.start();
            if (getWindowVisibility() != VISIBLE) {
                clock.pause();
            }
        } else {
            elapsed = FADE_IN_MS + TRAVEL_MS * 0.40f;
        }
        invalidate();
    }

    public void stop() {
        clock.cancel();
        restartOnAttach = false;
        elapsed = CYCLE_MS;
        invalidate();
    }

    void replayIfIdle() {
        if (elapsed >= ACTIVE_MS) {
            replay();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (restartOnAttach) {
            restartOnAttach = false;
            replay();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        stop();
        super.onDetachedFromWindow();
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (clock.isStarted()) {
            if (visibility == VISIBLE) {
                clock.resume();
            } else {
                clock.pause();
            }
        }
    }

    private void advance(long deltaTime) {
        // A resume or a slow frame should not skip over a visible edge.
        elapsed += Math.min(64, Math.max(0, deltaTime)) * speed;
        if (looping) {
            elapsed %= CYCLE_MS;
        } else if (elapsed >= ACTIVE_MS) {
            elapsed = CYCLE_MS;
            clock.cancel();
        }
        invalidate();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        edge.reset();
        float inset = Math.min(dp(2f), Math.min(width, height) * 0.05f);
        float left = inset;
        float top = inset;
        float right = width - inset;
        float bottom = height - inset;
        float radius = Math.min(dp(31f), Math.min(right - left, bottom - top) * 0.5f);

        // Open path around the corners. The bottom edge is deliberately skipped.
        edge.moveTo(left + radius, bottom);
        edge.quadTo(left, bottom, left, bottom - radius);
        edge.lineTo(left, top + radius);
        edge.quadTo(left, top, left + radius, top);
        edge.lineTo(right - radius, top);
        edge.quadTo(right, top, right, top + radius);
        edge.lineTo(right, bottom - radius);
        edge.quadTo(right, bottom, right - radius, bottom);
        route.setPath(edge, false);
        routeLength = route.getLength();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (routeLength == 0f || elapsed >= ACTIVE_MS) {
            return;
        }
        float progress = Math.max(0f, Math.min(1f, (elapsed - FADE_IN_MS) / TRAVEL_MS));
        float strength = smooth(elapsed / FADE_IN_MS)
                * (1f - smooth((elapsed - ARRIVAL_MS) / FADE_OUT_MS));
        if (direction == Direction.BOTH_SIDES) {
            float distance = routeLength * progress * 0.5f;
            drawLight(canvas, distance, 1, strength * 0.76f);
            drawLight(canvas, routeLength - distance, -1, strength * 0.76f);
        } else {
            int sign = direction == Direction.LEFT_TO_RIGHT ? 1 : -1;
            float distance = routeLength * (sign == 1 ? progress : 1f - progress);
            drawLight(canvas, distance, sign, strength);
        }
    }

    private void drawLight(Canvas canvas, float head, int sign, float strength) {
        switch (effect) {
            case MIST:
                drawTrail(canvas, head, sign, strength, 158f, 8, 54f, coloredBloom);
                drawBloom(canvas, head, 70f, 83f, 0.61f * strength, coloredBloom);
                drawBloom(canvas, head, 53f, 41f, 0.67f * strength, bloom);
                break;
            case WAVE:
                float pulse = 0.5f + 0.5f * (float) Math.sin(elapsed * 0.012f);
                drawTrail(canvas, head, sign, strength, 125f, 7, 37f, coloredBloom);
                drawBloom(canvas, head - dp(46f) * sign, 67f, 57f + pulse * 22f,
                        0.65f * strength, coloredBloom);
                drawBloom(canvas, head, 48f + pulse * 22f, 34f + pulse * 27f,
                        0.78f * strength, bloom);
                break;
            case ECHO:
                drawBloom(canvas, head - dp(174f) * sign, 39f, 53f,
                        0.29f * strength, coloredBloom);
                drawBloom(canvas, head - dp(88f) * sign, 41f, 57f,
                        0.48f * strength, coloredBloom);
                drawBloom(canvas, head, 56f, 69f, 0.88f * strength, bloom);
                break;
            case AURORA:
                float drift = 0.5f + 0.5f * (float) Math.sin(elapsed * 0.006f);
                drawTrail(canvas, head, sign, strength, 231f, 10, 67f, auroraBloom);
                drawBloom(canvas, head - dp(56f) * sign, 104f, 91f + drift * 24f,
                        0.57f * strength, auroraBloom);
                drawBloom(canvas, head, 81f, 53f + drift * 20f, 0.81f * strength, bloom);
                break;
        }
    }

    private void drawTrail(Canvas canvas, float head, int sign, float strength,
                           float length, int count, float width, Shader shader) {
        for (int index = count; index >= 1; index--) {
            float fraction = index / (float) (count + 1);
            float weight = 1f - fraction;
            drawBloom(canvas, head - dp(length * fraction) * sign, 38f, width,
                    0.40f * weight * weight * strength, shader);
        }
    }

    private void drawBloom(Canvas canvas, float distance, float along, float across,
                           float opacity, Shader gradient) {
        if (distance < 0f || distance > routeLength || opacity <= 0f
                || !route.getPosTan(distance, position, tangent)) {
            return;
        }
        paint.setShader(gradient);
        paint.setAlpha(Math.round(opacity * 255f));
        int checkpoint = canvas.save();
        canvas.translate(position[0], position[1]);
        canvas.rotate((float) Math.toDegrees(Math.atan2(tangent[1], tangent[0])));
        canvas.scale(dp(along), dp(across));
        canvas.drawCircle(0f, 0f, 1f, paint);
        canvas.restoreToCount(checkpoint);
    }

    private Shader newBloom(int color, int center) {
        int rgb = color & 0x00FFFFFF;
        int[] stops = { center, 0xBA000000 | rgb, 0x51000000 | rgb,
                0x13000000 | rgb, rgb };
        return new RadialGradient(0f, 0f, 1f, stops, BLOOM_STOPS, Shader.TileMode.CLAMP);
    }

    private static int mix(int color, int other, float amount) {
        return Color.rgb(
                Math.round(Color.red(color) + (Color.red(other) - Color.red(color)) * amount),
                Math.round(Color.green(color) + (Color.green(other) - Color.green(color)) * amount),
                Math.round(Color.blue(color) + (Color.blue(other) - Color.blue(color)) * amount));
    }

    private static float smooth(float value) {
        float t = Math.max(0f, Math.min(1f, value));
        return t * t * (3f - 2f * t);
    }

    private float dp(float value) {
        return value * density;
    }
}


