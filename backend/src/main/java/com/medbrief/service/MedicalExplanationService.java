package com.medbrief.service;

import com.medbrief.dto.ExplanationItem;
import com.medbrief.entity.ReportMeasurement;
import com.medbrief.util.RiskAssessment;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class MedicalExplanationService {

    private static final Map<String, Term> TERMS = new LinkedHashMap<>();

    static {
        // Diabetes / glucose
        term("glucose", "Glucose", "Measures the amount of sugar (glucose) in your blood.",
            "Fasting: about 70–99 mg/dL. After meals: usually under 140 mg/dL.",
            "Fasting glucose is the sugar level after not eating for at least 8 hours.");
        term("fasting glucose", "Fasting Glucose", "Measures blood sugar after an overnight fast.",
            "About 70–99 mg/dL is considered normal.");
        term("postprandial glucose", "Post-Prandial Glucose", "Measures blood sugar after a meal.",
            "Usually under 140 mg/dL about two hours after eating.");
        term("hba1c", "HbA1c (Glycated Hemoglobin)", "Shows your average blood sugar over the past 2–3 months.",
            "Normal: under 5.7%. Prediabetes: 5.7–6.4%. Diabetes: 6.5%+.",
            "HbA1c reflects long-term glucose control rather than a single reading.");
        term("glycated hemoglobin", "HbA1c (Glycated Hemoglobin)", "Shows your average blood sugar over the past 2–3 months.",
            "Normal: under 5.7%.");

        // Blood pressure
        term("systolic", "Systolic Blood Pressure", "The pressure in your arteries when your heart beats.",
            "About 90–120 mmHg is normal; under 90 may be low.");
        term("diastolic", "Diastolic Blood Pressure", "The pressure in your arteries when your heart rests between beats.",
            "About 60–80 mmHg is normal; under 60 may be low.");
        term("blood pressure", "Blood Pressure", "The force of blood against your artery walls, reported as systolic/diastolic.",
            "Normal is around 90–120 / 60–80 mmHg.");

        // Lipids
        term("total cholesterol", "Total Cholesterol", "The total amount of cholesterol in your blood.",
            "Under 200 mg/dL is desirable.");
        term("ldl", "LDL Cholesterol", "Often called 'bad' cholesterol; high levels can raise heart risk.",
            "Under 100 mg/dL is generally desirable; under 70 for high risk.");
        term("ldl cholesterol", "LDL Cholesterol", "Often called 'bad' cholesterol; high levels can raise heart risk.",
            "Under 100 mg/dL is generally desirable.");
        term("hdl", "HDL Cholesterol", "Often called 'good' cholesterol; helps remove cholesterol from arteries.",
            "40 mg/dL or higher is generally considered acceptable; higher is often better.");
        term("hdl cholesterol", "HDL Cholesterol", "Often called 'good' cholesterol; helps remove cholesterol from arteries.",
            "40 mg/dL or higher is generally considered acceptable.");
        term("triglycerides", "Triglycerides", "A type of fat in the blood that stores excess energy from food.",
            "Under 150 mg/dL is normal.");
        term("triglyceride", "Triglycerides", "A type of fat in the blood that stores excess energy from food.",
            "Under 150 mg/dL is normal.");

        // Blood / general labs
        term("hemoglobin", "Hemoglobin (Hb)", "The protein in red blood cells that carries oxygen.",
            "About 12–17.5 g/dL depending on age and sex.");
        term("haemoglobin", "Hemoglobin (Hb)", "The protein in red blood cells that carries oxygen.",
            "About 12–17.5 g/dL depending on age and sex.");
        term("wbc", "White Blood Cell Count (WBC)", "Measures the cells that help fight infection.",
            "About 4,000–11,000 cells/µL is typical.");
        term("rbc", "Red Blood Cell Count (RBC)", "Measures the number of red blood cells.",
            "Roughly 4.5–5.9 million cells/µL for adults, varying by sex.");
        term("hematocrit", "Hematocrit (PCV)", "The proportion of blood volume made up by red blood cells.",
            "About 36–50% depending on age and sex.");
        term("pcv", "Hematocrit (PCV)", "The proportion of blood volume made up by red blood cells.",
            "About 36–50% depending on age and sex.");
        term("platelets", "Platelets", "Cell fragments that help blood clot.",
            "About 150,000–450,000/µL is typical.");

        // Kidney / liver / other
        term("creatinine", "Creatinine", "A waste marker used to assess kidney function.",
            "About 0.6–1.2 mg/dL depending on age, sex, and muscle mass.");
        term("urea", "Urea", "A waste product from protein breakdown, used to assess kidney function.",
            "About 15–50 mg/dL is typical (lab-dependent).");
        term("tsh", "TSH (Thyroid Stimulating Hormone)", "Helps assess thyroid gland function.",
            "About 0.4–4.0 mIU/L is typical (lab-dependent).");
        term("vitamin d", "Vitamin D", "Measures vitamin D levels important for bone and immune health.",
            "About 20–50 ng/mL is generally considered sufficient.");
        term("vitamin b12", "Vitamin B12", "Measures vitamin B12, important for nerves and blood cells.",
            "About 200–900 pg/mL is typical (lab-dependent).");
        term("alt", "ALT (SGPT)", "An enzyme mainly found in the liver; elevated levels can suggest liver stress.",
            "Often about 7–56 U/L (lab-dependent).");
        term("alt sgpt", "ALT (SGPT)", "An enzyme mainly found in the liver; elevated levels can suggest liver stress.",
            "Often about 7–56 U/L (lab-dependent).");
        term("ast", "AST (SGOT)", "An enzyme found in the liver and other organs; elevated levels can be a sign of injury.",
            "Often about 8–48 U/L (lab-dependent).");
        term("ast sgot", "AST (SGOT)", "An enzyme found in the liver and other organs; elevated levels can be a sign of injury.",
            "Often about 8–48 U/L (lab-dependent).");
        term("bilirubin", "Bilirubin", "A yellow pigment produced during red blood cell breakdown; high levels can affect the liver.",
            "Often about 0.1–1.2 mg/dL (lab-dependent).");
        term("creatinine clearane", "Creatinine Clearance", "Estimates how well your kidneys filter waste.",
            "Often around 90–120 mL/min for healthy adults.");
    }

    public List<ExplanationItem> explainReport(List<ReportMeasurement> measurements) {
        List<ExplanationItem> result = new ArrayList<>();
        for (ReportMeasurement m : measurements) {
            RiskAssessment.Range risk = RiskAssessment.classify(
                m.getTestName(), m.getValue(), m.getReferenceMin(), m.getReferenceMax());
            result.add(explain(m.getTestName(), m.getValue(), m.getUnit(),
                m.getReferenceMin(), m.getReferenceMax(), m.getTestDate(), risk));
        }
        return result;
    }

    public ExplanationItem explain(String testName, String value, String unit,
                                   String referenceMin, String referenceMax,
                                   java.time.LocalDate testDate, RiskAssessment.Range risk) {
        Term term = lookup(testName);
        String displayName = term != null ? term.displayName : (testName != null ? testName : "Lab measurement");
        String whatItMeasures = term != null ? term.whatItMeasures
            : "This test helps assess a specific health marker. Your doctor can interpret it in context.";
        String normalRangeHint = term != null ? term.normalRangeHint
            : "Reference range: " + (referenceMin != null ? referenceMin : "—") + " – " + (referenceMax != null ? referenceMax : "—");

        String interpretation = buildInterpretation(risk, displayName, value, unit, referenceMin, referenceMax);
        String nextStep = nextStepFor(risk);

        return new ExplanationItem(
            testName,
            displayName,
            value,
            unit,
            referenceMin,
            referenceMax,
            testDate,
            risk != null ? risk.status() : RiskAssessment.UNKNOWN,
            risk != null ? risk.reason() : null,
            whatItMeasures,
            normalRangeHint,
            interpretation,
            nextStep
        );
    }

    private String buildInterpretation(RiskAssessment.Range risk, String displayName, String value, String unit,
                                      String referenceMin, String referenceMax) {
        String reading = value + (unit != null ? " " + unit : "");
        switch (risk != null ? risk.status() : RiskAssessment.UNKNOWN) {
            case RiskAssessment.NORMAL:
                return "Your " + displayName + " of " + reading + " is within the expected range. "
                    + "This is generally a reassuring result.";
            case RiskAssessment.LOW:
                return "Your " + displayName + " of " + reading + " is lower than the typical range. "
                    + "This can have many causes and is not automatically a problem.";
            case RiskAssessment.HIGH:
                return "Your " + displayName + " of " + reading + " is higher than the typical range. "
                    + "This can be due to diet, lifestyle, or other factors, and should be reviewed with your doctor.";
            case RiskAssessment.CRITICAL:
                return "Your " + displayName + " of " + reading + " is well outside the typical range. "
                    + "Please contact your healthcare provider promptly for advice.";
            default:
                return "We could not fully interpret your " + displayName + " of " + reading
                    + " without a clear reference range. Please discuss it with your doctor.";
        }
    }

    private String nextStepFor(RiskAssessment.Range risk) {
        if (risk == null) return "Discuss this result with your doctor.";
        switch (risk.status()) {
            case RiskAssessment.CRITICAL:
                return "Contact your healthcare provider promptly if you have symptoms.";
            case RiskAssessment.HIGH:
            case RiskAssessment.LOW:
                return "Review this result with your doctor and discuss any needed follow-up.";
            default:
                return "No action needed; keep routine check-ups with your doctor.";
        }
    }

    private Term lookup(String testName) {
        if (testName == null) return null;
        String key = testName.trim().toLowerCase(Locale.ROOT).replaceAll("\\s*\\([^)]*\\)", "").trim();
        if (TERMS.containsKey(key)) return TERMS.get(key);
        for (Map.Entry<String, Term> entry : TERMS.entrySet()) {
            if (key.contains(entry.getKey())) return entry.getValue();
        }
        return null;
    }

    private static void term(String key, String displayName, String whatItMeasures, String normalRangeHint, String... ignored) {
        TERMS.put(key, new Term(displayName, whatItMeasures, normalRangeHint));
    }

    private static final class Term {
        final String displayName;
        final String whatItMeasures;
        final String normalRangeHint;

        Term(String displayName, String whatItMeasures, String normalRangeHint) {
            this.displayName = displayName;
            this.whatItMeasures = whatItMeasures;
            this.normalRangeHint = normalRangeHint;
        }
    }
}