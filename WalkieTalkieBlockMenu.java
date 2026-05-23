package com.walkietalkie.mod.util;

/**
 * Handles frequency validation and signal quality calculation.
 *
 * Frequencies: 1.0 to 12.0 (step 0.5)
 * Distance thresholds:
 *   0 – 100000 blocks  → perfect signal (100%)
 *   100000 – 100050    → degrading signal (linear drop from 100% to 0%)
 *   > 100050           → no signal
 */
public class FrequencyUtil {

    public static final float MIN_FREQ = 1.0f;
    public static final float MAX_FREQ = 12.0f;
    public static final float FREQ_STEP = 0.5f;

    /** Distance where signal starts degrading */
    public static final double SIGNAL_START_DEGRADE = 100_000.0;
    /** Distance where signal is completely lost */
    public static final double SIGNAL_LOST = 100_050.0;

    /**
     * Returns signal quality from 0.0 (no signal) to 1.0 (perfect).
     */
    public static float getSignalQuality(double distance) {
        if (distance <= SIGNAL_START_DEGRADE) return 1.0f;
        if (distance >= SIGNAL_LOST) return 0.0f;
        double range = SIGNAL_LOST - SIGNAL_START_DEGRADE;
        double excess = distance - SIGNAL_START_DEGRADE;
        return (float) (1.0 - (excess / range));
    }

    public static boolean hasSignal(double distance) {
        return distance < SIGNAL_LOST;
    }

    /** Clamp and round frequency to nearest valid step */
    public static float clampFrequency(float freq) {
        freq = Math.max(MIN_FREQ, Math.min(MAX_FREQ, freq));
        // Round to nearest 0.5
        return Math.round(freq * 2) / 2.0f;
    }

    public static float nextFrequency(float current) {
        float next = current + FREQ_STEP;
        if (next > MAX_FREQ) next = MIN_FREQ;
        return clampFrequency(next);
    }

    public static float prevFrequency(float current) {
        float prev = current - FREQ_STEP;
        if (prev < MIN_FREQ) prev = MAX_FREQ;
        return clampFrequency(prev);
    }

    /** Format frequency for display e.g. "7.5 MHz" */
    public static String formatFrequency(float freq) {
        if (freq == (int) freq) {
            return (int) freq + ".0 MHz";
        }
        return freq + " MHz";
    }

    /** Get static/noise level text based on signal quality */
    public static String getStaticLevel(float quality) {
        if (quality >= 1.0f) return "Чисто";
        if (quality >= 0.7f) return "Лёгкие помехи";
        if (quality >= 0.4f) return "Сильные помехи";
        if (quality > 0.0f) return "Почти нет связи";
        return "Нет сигнала";
    }
}
