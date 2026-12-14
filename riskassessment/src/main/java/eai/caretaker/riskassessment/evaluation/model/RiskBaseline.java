package eai.caretaker.riskassessment.evaluation.model;

import eai.caretaker.common.profile.RiskGroup;

import java.time.Instant;
import java.util.List;
import java.util.Set;


public record RiskBaseline(
        String patientId,
        String name,
        Set<RiskGroup> riskGroups,
        int heartRateWarning,
        int heartRateCritical,
        int spo2Warning,
        int spo2Critical,
        List<String> reasons,
        Instant basedOnProfileAt
) {
}
