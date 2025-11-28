package silly.homak.betterlightmap.mixin;

import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import silly.homak.betterlightmap.config.LightmapConfig;

@Mixin(LightmapTextureManager.class)
public class LightmapTextureManagerMixin {
    @Unique
    private LightmapConfig betterLightmap$config;

    @Unique
    private float[] betterLightmap$getBrightColor() {
        if (betterLightmap$config == null) {
            betterLightmap$config = AutoConfig.getConfigHolder(LightmapConfig.class).getConfig();
        }

        int color = betterLightmap$config.colors.brightColor;
        return new float[] {
                ((color >> 16) & 0xFF) / 255f,
                ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f
        };
    }

    @Unique
    private float[] betterLightmap$getDarkColor() {
        if (betterLightmap$config == null) {
            betterLightmap$config = AutoConfig.getConfigHolder(LightmapConfig.class).getConfig();
        }

        int color = betterLightmap$config.colors.darkColor;
        return new float[] {
                ((color >> 16) & 0xFF) / 255f,
                ((color >> 8) & 0xFF) / 255f,
                (color & 0xFF) / 255f
        };
    }

    @Unique
    private float betterLightmap$getBrightStrength() {
        if (betterLightmap$config == null) {
            betterLightmap$config = AutoConfig.getConfigHolder(LightmapConfig.class).getConfig();
        }
        return betterLightmap$config.colors.brightStrength / 100f;
    }

    @Unique
    private float betterLightmap$getDarkStrength() {
        if (betterLightmap$config == null) {
            betterLightmap$config = AutoConfig.getConfigHolder(LightmapConfig.class).getConfig();
        }
        return betterLightmap$config.colors.darkStrength / 100f;
    }

    @Unique
    private boolean betterLightmap$isEnabled() {
        if (betterLightmap$config == null) {
            betterLightmap$config = AutoConfig.getConfigHolder(LightmapConfig.class).getConfig();
        }
        return betterLightmap$config.enabled;
    }

    @Unique
    private int betterLightmap$applyTintBlockLight(NativeImage image, int x, int y, int colorPacked) {
        if (!betterLightmap$isEnabled()) {
            image.setColor(x, y, colorPacked);
            return colorPacked;
        }

        if (x == 15 && y == 15) return colorPacked;

        int a = (colorPacked >>> 24) & 0xFF;
        int b = (colorPacked >>> 16) & 0xFF;
        int g = (colorPacked >>> 8) & 0xFF;
        int r = colorPacked & 0xFF;

        float rf = r / 255f;
        float gf = g / 255f;
        float bf = b / 255f;

        float luminance = 0.2126f * rf + 0.7152f * gf + 0.0722f * bf;
        float brightness = Math.max(0f, Math.min(1f, luminance));
        float darkness = 1f - brightness;

        float[] brightColor = betterLightmap$getBrightColor();
        float[] darkColor = betterLightmap$getDarkColor();
        float brightStrength = betterLightmap$getBrightStrength();
        float darkStrength = betterLightmap$getDarkStrength();

        float targetR = (x < 16) ? betterLightmap$lerp(darkColor[0], brightColor[0], brightness) : rf;
        float targetG = (x < 16) ? betterLightmap$lerp(darkColor[1], brightColor[1], brightness) : gf;
        float targetB = (x < 16) ? betterLightmap$lerp(darkColor[2], brightColor[2], brightness) : bf;

        float dynamicTint = brightStrength + (darkStrength * darkness);

        rf = betterLightmap$lerp(rf, targetR, dynamicTint);
        gf = betterLightmap$lerp(gf, targetG, dynamicTint);
        bf = betterLightmap$lerp(bf, targetB, dynamicTint);

        if (brightness < 0.12f) {
            float extra = (0.12f - brightness) / 0.12f;
            rf = betterLightmap$lerp(rf, darkColor[0], 0.5f * extra);
            gf = betterLightmap$lerp(gf, darkColor[1], 0.5f * extra);
            bf = betterLightmap$lerp(bf, darkColor[2], 0.5f * extra);
        }

        int nr = betterLightmap$clamp((int)(rf * 255f));
        int ng = betterLightmap$clamp((int)(gf * 255f));
        int nb = betterLightmap$clamp((int)(bf * 255f));

        int newPacked = (a << 24) | (nb << 16) | (ng << 8) | nr;
        image.setColor(x, y, newPacked);
        return newPacked;
    }

    @Unique
    private static int betterLightmap$clamp(int v) {
        if (v < 0) return 0;
        if (v > 255) return 255;
        return v;
    }

    @Unique
    private static float betterLightmap$lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    @Redirect(method = "update",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/texture/NativeImage;setColor(III)V"))
    private void redirectSetColor(NativeImage image, int x, int y, int color) {
        betterLightmap$applyTintBlockLight(image, x, y, color);
    }
}