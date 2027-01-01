package com.medbrief.util;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Classifies a lab/biomarker value against a reference range, falling back to
 * common clinical reference ranges when a report does not specify one.
 */
public final class RiskAssessment {

    public static final String NORMAL = "NORMAL";
    public static final String LOW = "LOW";
    public static final String HIGH = "HIGH";
    public static final String CRITICAL = "CRITICAL";
    public static final String UNKNOWN = "UNKNOWN";

    private static final Map<String, double[]> FALLBACK_RANGES = new HashMap<>();

    static {
        put("hba1c", 4.0, 5.7);
        put("glycated hemoglobin", 4.0, 5.7);
        put("glycated haemoglobin", 4.0, 5.7);
        put("fasting glucose", 70.0, 99.0);
        put("fasting blood sugar", 70.0, 99.0);
        put("blood sugar", 70.0, 99.0);
        put("glucose", 70.0, 99.0);
        put("blood sugar after food", 70.0, 140.0);
        put("postprandial glucose", 70.0, 140.0);
        put("total cholesterol", 0.0, 200.0);
        put("ldl", 0.0, 100.0);
        put("ldl cholesterol", 0.0, 100.0);
        put("hdl", 40.0, 60.0);
        put("hdl cholesterol", 40.0, 60.0);
        put("triglycerides", 0.0, 150.0);
        put("triglyceride", 0.0, 150.0);
        put("systolic bp", 90.0, 120.0);
        put("systolic blood pressure", 90.0, 120.0);
        put("diastolic bp", 60.0, 80.0);
        put("diastolic blood pressure", 60.0, 80.0);
        put("blood pressure", 90.0, 120.0);
        put("hemoglobin", 12.0, 17.5);
        put("haemoglobin", 12.0, 17.5);
        put("creatinine", 0.6, 1.2);
        put("ast", 0.0, 40.0);
        put("alt", 0.0, 40.0);
        put("urea", 15.0, 50.0);
        put("uric acid", 2.4, 7.0);
        put("vitamin d", 20.0, 50.0);
        put("vitamin b12", 200.0, 900.0);
        put("tsh", 0.4, 4.0);
        put("sodium", 135.0, 145.0);
        put("potassium", 3.5, 5.1);
    }

    private RiskAssessment() {
    }

    private static void put(String key, double min, double max) {
        FALLBACK_RANGES.put(key, new double[]{min, max});
    }

    public static Range classify(String testName, String value, String referenceMin, String referenceMax) {
        Double numeric = parseNumber(value);
        if (numeric == null) {
            return new Range(UNKNOWN, "Value is not numeric", referenceMin, referenceMax);
        }

        Double min = parseNumber(referenceMin);
        Double max = parseNumber(referenceMax);

        if (min == null && max == null) {
            double[] fallback = lookupFallback(testName);
            if (fallback != null) {
                min = fallback[0];
                max = fallback[1];
            }
        }

        if (min == null && max == null) {
            return new Range(UNKNOWN, "No reference range available", referenceMin, referenceMax);
        }

        boolean belowMin = min != null && numeric < min;
        boolean aboveMax = max != null && numeric > max;

        if (!belowMin && !aboveMax) {
            return new Range(NORMAL, "Within reference range", referenceMin, referenceMax);
        }

        boolean critical = false;
        double deviation = belowMin ? (min - numeric) : (numeric - max);
        if (min != null && max != null) {
            double span = Math.max(max - min, 1e-9);
            critical = deviation >= span * 1.5;
        } else if (min == null && max != null) {
            critical = deviation >= max * 0.6;
        } else if (max == null && min != null) {
            critical = numeric > 0 && deviation >= min * 3;
        }

        String reason = belowMin
            ? (critical ? "Below lower reference range (critical)" : "Below lower reference range")
            : (critical ? "Above upper reference range (critical)" : "Above upper reference range");

        return new Range(critical ? CRITICAL : (belowMin ? LOW : HIGH), reason, referenceMin, referenceMax);
    }

    public static String classifyStatus(String testName, String value, String referenceMin, String referenceMax) {
        return classify(testName, value, referenceMin, referenceMax).status();
    }

    private static Double parseNumber(String value) {
        if (value == null) return null;
        String cleaned = value.trim().replaceAll("[^0-9eE+\\-\\.]", "");
        if (cleaned.isEmpty()) return null;
        try {
            return new BigDecimal(cleaned).doubleValue();
        } catch (Exception e) {
            return null;
        }
    }

    private static double[] lookupFallback(String testName) {
        if (testName == null) return null;
        String key = testName.trim().toLowerCase(Locale.ROOT).replaceAll("\\s*\\([^)]*\\)", "").trim();
        double[] range = FALLBACK_RANGES.get(key);
        if (range != null) return range;
        for (Map.Entry<String, double[]> entry : FALLBACK_RANGES.entrySet()) {
            if (key.contains(entry.getKey())) return entry.getValue();
        }
        return null;
    }

    public record Range(String status, String reason, String referenceMin, String referenceMax) {
        public boolean isOutOfRange() {
            return !(NORMAL.equals(status) || UNKNOWN.equals(status));
        }
    }
}