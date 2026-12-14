package eai.caretaker.riskassessment.evaluation;

import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.RiskGroup;
import eai.caretaker.riskassessment.evaluation.model.RiskBaseline;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Component
public class RiskEvaluator {

    static final int DEFAULT_HR_WARNING = 100;
    static final int DEFAULT_HR_CRITICAL = 120;
    static final int DEFAULT_SPO2_WARNING = 94;
    static final int DEFAULT_SPO2_CRITICAL = 90;

    public RiskBaseline baselineFor(PatientProfile profile, Instant profileAt) {
        int hrWarning = DEFAULT_HR_WARNING;
        int hrCritical = DEFAULT_HR_CRITICAL;
        int spo2Warning = DEFAULT_SPO2_WARNING;
        int spo2Critical = DEFAULT_SPO2_CRITICAL;
        List<String> reasons = new ArrayList<>();

        if (profile.riskGroups().contains(RiskGroup.CARDIAC)) {
            hrWarning = 90;
            hrCritical = 110;
            reasons.add("Heart condition: alert earlier on a high heart rate");
        }
        if (profile.riskGroups().contains(RiskGroup.RESPIRATORY)) {
            spo2Warning = 91;
            spo2Critical = 88;
            reasons.add("Chronic lung condition: a lower oxygen saturation is expected");
        }
        if (profile.age() != null && profile.age() >= 75) {
            hrWarning -= 5;
            hrCritical -= 5;
            reasons.add("Age 75 or older: heart-rate thresholds 5 bpm lower");
        }
        if (reasons.isEmpty()) {
            reasons.add("No known risk factors: default thresholds");
        }

        return new RiskBaseline(profile.patientId(), profile.name(), profile.riskGroups(),
                hrWarning, hrCritical, spo2Warning, spo2Critical, List.copyOf(reasons), profileAt);
    }
}
