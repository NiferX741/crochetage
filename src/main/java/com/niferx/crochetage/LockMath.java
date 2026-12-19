package com.niferx.crochetage;

import net.minecraft.util.RandomSource;

public final class LockMath {
    private LockMath() {}

    public static double needle(long gameTime, float partial, long start, int period) {
        double elapsed = (gameTime - start) + partial;
        if (elapsed < 0.0) {
            elapsed = 0.0;
        }
        double mod = elapsed % period;
        double half = period / 2.0;
        if (mod <= half) {
            return mod / half;
        }
        return (period - mod) / half;
    }

    public static float zoneCenter(long seed, int pin) {
        RandomSource random = RandomSource.create(seed ^ (pin + 1L) * 0x9E3779B97L);
        return 0.24f + random.nextFloat() * 0.52f;
    }

    public static boolean inZone(double needle, float center, float width) {
        return Math.abs(needle - center) <= width / 2.0;
    }

    public static int encodeNeedle(double needle) {
        int scaled = (int) Math.round(Math.clamp(needle, 0.0, 1.0) * 1000.0);
        return 1 + scaled;
    }

    public static double decodeNeedle(int buttonId) {
        if (buttonId < 1 || buttonId > 1001) {
            return Double.NaN;
        }
        return (buttonId - 1) / 1000.0;
    }
}
