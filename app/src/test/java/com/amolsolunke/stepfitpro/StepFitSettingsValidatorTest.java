package com.amolsolunke.stepfitpro;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StepFitSettingsValidatorTest {
    @Test
    public void acceptsWeightAtInclusiveBounds() {
        assertTrue(StepFitSettingsValidator.isValidWeightKg(1.0f));
        assertTrue(StepFitSettingsValidator.isValidWeightKg(70.0f));
        assertTrue(StepFitSettingsValidator.isValidWeightKg(500.0f));
    }

    @Test
    public void rejectsInvalidWeightValues() {
        assertFalse(StepFitSettingsValidator.isValidWeightKg(0.0f));
        assertFalse(StepFitSettingsValidator.isValidWeightKg(-1.0f));
        assertFalse(StepFitSettingsValidator.isValidWeightKg(500.1f));
        assertFalse(StepFitSettingsValidator.isValidWeightKg(Float.NaN));
        assertFalse(StepFitSettingsValidator.isValidWeightKg(Float.POSITIVE_INFINITY));
        assertFalse(StepFitSettingsValidator.isValidWeightKg(Float.NEGATIVE_INFINITY));
    }

    @Test
    public void acceptsStrideAtInclusiveBounds() {
        assertTrue(StepFitSettingsValidator.isValidStrideCm(1.0f));
        assertTrue(StepFitSettingsValidator.isValidStrideCm(75.0f));
        assertTrue(StepFitSettingsValidator.isValidStrideCm(250.0f));
    }

    @Test
    public void rejectsInvalidStrideValues() {
        assertFalse(StepFitSettingsValidator.isValidStrideCm(0.0f));
        assertFalse(StepFitSettingsValidator.isValidStrideCm(-1.0f));
        assertFalse(StepFitSettingsValidator.isValidStrideCm(250.1f));
        assertFalse(StepFitSettingsValidator.isValidStrideCm(Float.NaN));
        assertFalse(StepFitSettingsValidator.isValidStrideCm(Float.POSITIVE_INFINITY));
        assertFalse(StepFitSettingsValidator.isValidStrideCm(Float.NEGATIVE_INFINITY));
    }

    @Test
    public void validatesKnownMeasurementKeysOnly() {
        assertTrue(StepFitSettingsValidator.isValidMeasurement("weight", 70.0f));
        assertTrue(StepFitSettingsValidator.isValidMeasurement("stride", 75.0f));
        assertFalse(StepFitSettingsValidator.isValidMeasurement("goal", 7000.0f));
        assertFalse(StepFitSettingsValidator.isValidMeasurement(null, 75.0f));
    }

    @Test
    public void invalidPersistedValuesFallBackToSafeDefaults() {
        assertEquals(70.0f, StepFitSettingsValidator.validWeightOrDefault(Float.NaN), 0.0f);
        assertEquals(70.0f, StepFitSettingsValidator.validWeightOrDefault(900.0f), 0.0f);
        assertEquals(75.0f, StepFitSettingsValidator.validStrideOrDefault(Float.POSITIVE_INFINITY), 0.0f);
        assertEquals(75.0f, StepFitSettingsValidator.validStrideOrDefault(0.0f), 0.0f);
        assertEquals(73.5f, StepFitSettingsValidator.validWeightOrDefault(73.5f), 0.0f);
        assertEquals(82.5f, StepFitSettingsValidator.validStrideOrDefault(82.5f), 0.0f);
    }
}
