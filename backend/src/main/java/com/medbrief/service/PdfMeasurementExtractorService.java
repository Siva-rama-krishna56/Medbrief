package com.medbrief.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfMeasurementExtractorService {

    private static final Pattern DATE_PATTERN_1 = Pattern.compile("(\\d{1,2})[-/](Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[-/](\\d{4})");
    private static final Pattern DATE_PATTERN_2 = Pattern.compile("(\\d{4})-(\\d{2})-(\\d{2})");
    private static final Pattern DATE_PATTERN_3 = Pattern.compile("(\\d{1,2})[/-](\\d{1,2})[/-](\\d{2,4})");

    private static final Pattern LINE_PATTERN = Pattern.compile("^(.+?)\\s+([\\d.,]+)\\s+(.+)$");

    private static final Pattern RANGE_MIN_MAX = Pattern.compile("([\\d.,]+)\\s*[\\u2013\\u2014\\u2212\\-–—]\\s*([\\d.,]+)");
    private static final Pattern RANGE_LESS_THAN = Pattern.compile("[<≤]\\s*([\\d.,]+)");
    private static final Pattern RANGE_GREATER_THAN = Pattern.compile("[>≥]\\s*([\\d.,]+)");
    private static final Pattern RANGE_GREATER_EQUAL = Pattern.compile("[≥?]\\s*([\\d.,]+)");

    public static class ExtractedMeasurement {
        public String testName;
        public String value;
        public String unit;
        public String referenceMin;
        public String referenceMax;
        public LocalDate testDate;

        public ExtractedMeasurement() {}

        public ExtractedMeasurement(String testName, String value, String unit,
                                    String referenceMin, String referenceMax, LocalDate testDate) {
            this.testName = testName;
            this.value = value;
            this.unit = unit;
            this.referenceMin = referenceMin;
            this.referenceMax = referenceMax;
            this.testDate = testDate;
        }
    }

    public List<ExtractedMeasurement> extractFromPdf(String filePath) {
        List<ExtractedMeasurement> results = new ArrayList<>();
        String text = extractText(filePath);
        if (text == null || text.isBlank()) {
            return results;
        }

        LocalDate detectedDate = detectDate(text);

        String[] lines = text.split("\\r?\\n");
        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) continue;

            if (isHeaderOrFooter(line)) continue;

            ExtractedMeasurement m = tryParse(line, detectedDate);
            if (m != null) {
                results.add(m);
            }
        }

        return results;
    }

    private String extractText(String filePath) {
        try (PDDocument document = Loader.loadPDF(new File(filePath))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate detectDate(String text) {
        // Prefer "Reported:" date
        Pattern reportedPattern = Pattern.compile("Reported:\\s*(\\d{1,2})-(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)-(\\d{4})");
        Matcher m = reportedPattern.matcher(text);
        if (m.find()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy");
                return LocalDate.parse(m.group(1) + "-" + m.group(2) + "-" + m.group(3), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        // Try "Collected:" date
        Pattern collectedPattern = Pattern.compile("Collected:\\s*(\\d{1,2})-(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)-(\\d{4})");
        m = collectedPattern.matcher(text);
        if (m.find()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy");
                return LocalDate.parse(m.group(1) + "-" + m.group(2) + "-" + m.group(3), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        // Try "Received:" date
        Pattern receivedPattern = Pattern.compile("Received:\\s*(\\d{1,2})-(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)-(\\d{4})");
        m = receivedPattern.matcher(text);
        if (m.find()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy");
                return LocalDate.parse(m.group(1) + "-" + m.group(2) + "-" + m.group(3), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        // Fallback: try any date pattern (but skip DOB line)
        String textWithoutDob = text.replaceAll("DOB\\s*/\\s*Age\\s*/\\s*Sex:.*", "");
        m = DATE_PATTERN_1.matcher(textWithoutDob);
        if (m.find()) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d-MMM-yyyy");
                return LocalDate.parse(m.group(1) + "-" + m.group(2) + "-" + m.group(3), formatter);
            } catch (DateTimeParseException ignored) {
            }
        }

        return LocalDate.now();
    }

    private boolean isHeaderOrFooter(String line) {
        String lower = line.toLowerCase();
        if (lower.contains("test parameter") || lower.contains("result unit") ||
            lower.contains("reference range") || lower.contains("flag") ||
            lower.contains("synthetic test data") || lower.contains("apex diagnostic") ||
            lower.contains("patient name") || lower.contains("patient id") ||
            lower.contains("ordering physician") || lower.contains("collected:") ||
            lower.contains("received:") || lower.contains("reported:") ||
            lower.contains("verified & signed") || lower.contains("end of synthetic") ||
            lower.contains("page 1 of") || lower.contains("critical alert:") ||
            lower.contains("anemia indicator:") || lower.contains("lipid status:") ||
            lower.contains("clinical notes") || lower.contains("interpretation")) {
            return true;
        }
        if (line.matches("^\\d+\\.\\s+[A-Z].*")) {
            return true;
        }
        if (line.matches("^[\\d\\s.,]+$")) {
            return true;
        }
        // Skip lines starting with "Critical", "Anemia", "Lipid"
        if (lower.startsWith("critical") || lower.startsWith("anemia") || lower.startsWith("lipid")) {
            return true;
        }
        return false;
    }

    private ExtractedMeasurement tryParse(String line, LocalDate detectedDate) {
        Matcher lineMatcher = LINE_PATTERN.matcher(line);
        if (!lineMatcher.matches()) {
            return null;
        }

        String name = lineMatcher.group(1).trim();
        String value = lineMatcher.group(2).trim();
        String rest = lineMatcher.group(3).trim();

        if (name.length() < 2 || name.matches("^\\d+$")) {
            return null;
        }

        String lowerName = name.toLowerCase();
        if (lowerName.equals("report") || lowerName.equals("patient") ||
            lowerName.equals("test") || lowerName.equals("result") ||
            lowerName.equals("unit") || lowerName.equals("reference") ||
            lowerName.equals("range") || lowerName.equals("flag") ||
            lowerName.equals("status") || lowerName.equals("normal") ||
            lowerName.equals("high") || lowerName.equals("low")) {
            return null;
        }

        String[] tokens = rest.split("\\s+");
        if (tokens.length == 0) {
            return null;
        }

        String unit = tokens[0];
        if (unit.matches("^[\\d.,]+$") || unit.startsWith("<") || unit.startsWith(">") ||
            unit.startsWith("?") || unit.startsWith("≥") || unit.startsWith("≤") ||
            unit.startsWith("≥") || unit.startsWith("≤")) {
            unit = null;
        }

        List<String> rangeTokens = new ArrayList<>();
        int startIdx = (unit == null) ? 0 : 1;
        for (int i = startIdx; i < tokens.length; i++) {
            String tok = tokens[i];
            if (tok.equalsIgnoreCase("Normal") || tok.equalsIgnoreCase("Low") ||
                tok.equalsIgnoreCase("High") || tok.equalsIgnoreCase("HH") ||
                tok.equalsIgnoreCase("H") || tok.equalsIgnoreCase("L") ||
                tok.startsWith("(")) {
                break;
            }
            rangeTokens.add(tok);
        }

        String rangeStr = String.join(" ", rangeTokens);

        String refMin = null;
        String refMax = null;

        Matcher rangeMatcher = RANGE_LESS_THAN.matcher(rangeStr);
        if (rangeMatcher.find()) {
            refMax = rangeMatcher.group(1);
        } else {
            rangeMatcher = RANGE_GREATER_THAN.matcher(rangeStr);
            if (rangeMatcher.find()) {
                refMin = rangeMatcher.group(1);
            } else {
                rangeMatcher = RANGE_GREATER_EQUAL.matcher(rangeStr);
                if (rangeMatcher.find()) {
                    refMin = rangeMatcher.group(1);
                } else {
                    rangeMatcher = RANGE_MIN_MAX.matcher(rangeStr);
                    if (rangeMatcher.find()) {
                        refMin = rangeMatcher.group(1);
                        refMax = rangeMatcher.group(2);
                    }
                }
            }
        }

        return new ExtractedMeasurement(
            name, value,
            (unit != null && !unit.isBlank()) ? unit : null,
            refMin, refMax, detectedDate
        );
    }
}