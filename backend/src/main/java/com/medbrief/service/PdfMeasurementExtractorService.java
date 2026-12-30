package com.medbrief.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class PdfMeasurementExtractorService {

    // Pattern 1: "TestName  Value  Unit  Min - Max"  (spaces)
    private static final Pattern PATTERN_SPACE = Pattern.compile(
        "^(?<name>[A-Za-z][A-Za-z\\s]{1,40}?)\\s{2,}(?<value>[\\d.,]+)\\s*(?<unit>[A-Za-z/%µ\\.]+)?\\s*(?<min>[\\d.,]+)\\s*[-–]\\s*(?<max>[\\d.,]+)\\s*$",
        Pattern.MULTILINE
    );

    // Pattern 2: "TestName: Value Unit (Min-Max)" or "TestName: Value Unit Min-Max"
    private static final Pattern PATTERN_COLON = Pattern.compile(
        "^(?<name>[A-Za-z][A-Za-z\\s]{1,40}?)\\s*:\\s*(?<value>[\\d.,]+)\\s*(?<unit>[A-Za-z/%µ\\.]+)?\\s*[\\(\\[]?\\s*(?<min>[\\d.,]+)\\s*[-–]\\s*(?<max>[\\d.,]+)\\s*[\\)\\]]?\\s*$",
        Pattern.MULTILINE
    );

    // Pattern 3: "TestName  Value  Unit" (no range)
    private static final Pattern PATTERN_NO_RANGE = Pattern.compile(
        "^(?<name>[A-Za-z][A-Za-z\\s]{1,40}?)\\s{2,}(?<value>[\\d.,]+)\\s*(?<unit>[A-Za-z/%µ\\.]+)?\\s*$",
        Pattern.MULTILINE
    );

    // Date pattern
    private static final Pattern DATE_PATTERN = Pattern.compile(
        "(\\d{1,2}[/-]\\d{1,2}[/-]\\d{2,4})|(\\d{4}-\\d{2}-\\d{2})"
    );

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
        Matcher m = DATE_PATTERN.matcher(text);
        if (m.find()) {
            String dateStr = m.group();
            try {
                if (dateStr.contains("-") && dateStr.length() == 10) {
                    return LocalDate.parse(dateStr);
                }
                // Try dd/MM/yyyy or MM/dd/yyyy
                String[] parts = dateStr.split("[/-]");
                if (parts.length == 3) {
                    int a = Integer.parseInt(parts[0]);
                    int b = Integer.parseInt(parts[1]);
                    int c = Integer.parseInt(parts[2]);
                    if (c < 100) c += 2000;
                    if (a > 12) {
                        // dd/MM/yyyy
                        return LocalDate.of(c, b, a);
                    } else {
                        // MM/dd/yyyy
                        return LocalDate.of(c, a, b);
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return LocalDate.now();
    }

    private ExtractedMeasurement tryParse(String line, LocalDate detectedDate) {
        // Try pattern with range (colon)
        Matcher m = PATTERN_COLON.matcher(line);
        if (m.matches()) {
            return buildMeasurement(m, detectedDate);
        }

        // Try pattern with range (spaces)
        m = PATTERN_SPACE.matcher(line);
        if (m.matches()) {
            return buildMeasurement(m, detectedDate);
        }

        // Try pattern without range
        m = PATTERN_NO_RANGE.matcher(line);
        if (m.matches()) {
            String name = m.group("name").trim();
            String value = m.group("value").trim();
            String unit = m.group("unit");
            // Only accept if name looks like a lab test (at least 2 chars, not a number)
            if (name.length() >= 2 && !name.matches("\\d+")) {
                return new ExtractedMeasurement(
                    name, value,
                    unit != null ? unit.trim() : null,
                    null, null, detectedDate
                );
            }
        }

        return null;
    }

    private ExtractedMeasurement buildMeasurement(Matcher m, LocalDate detectedDate) {
        String name = m.group("name").trim();
        String value = m.group("value").trim();
        String unit = m.group("unit");
        String min = m.group("min");
        String max = m.group("max");

        if (name.length() < 2) return null;

        return new ExtractedMeasurement(
            name, value,
            unit != null ? unit.trim() : null,
            min != null ? min.trim() : null,
            max != null ? max.trim() : null,
            detectedDate
        );
    }
}