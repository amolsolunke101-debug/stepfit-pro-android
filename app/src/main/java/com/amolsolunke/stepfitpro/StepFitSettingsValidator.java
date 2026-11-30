package com.amolsolunke.stepfitpro;

/**
 * Validates user-entered measurements used to estimate distance and calories.
 * Bounds prevent non-finite or physically implausible values from polluting
 * local history and cloud statistics.
 */
final class StepFitSettingsValidator {
    private static final float MIN_WEIGHT_KG = 1.0f;
    private static final float MAX_WEIGHT_KG = 500.0f;
    private static final float MIN_STRIDE_CM = 1.0f;
    private static final float MAX_STRIDE_CM = 250.0f;

    private StepFitSettingsValidator() {}

    static boolean isValidWeightKg(float value) {
        return Float.isFinite(value)
                && value >= MIN_WEIGHT_KG
                && value <= MAX_WEIGHT_KG;
    }

    static boolean isValidStrideCm(float value) {
        return Float.isFinite(value)
                && value >= MIN_STRIDE_CM
                && value <= MAX_STRIDE_CM;
    }

    static boolean isValidMeasurement(String key, float value) {
        if ("weight".equals(key)) return isValidWeightKg(value);
        if ("stride".equals(key)) return isValidStrideCm(value);
        return false;
    }

    static float validWeightOrDefault(float value) {
        return isValidWeightKg(value) ? value : 70.0f;
    }

    static float validStrideOrDefault(float value) {
        return isValidStrideCm(value) ? value : 75.0f;
    }
}
