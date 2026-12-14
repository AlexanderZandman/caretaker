package eai.caretaker.common.profile;

import java.time.Instant;
import java.util.List;
import java.util.Set;

/** Canonical patient profile */
public record PatientProfile(
        String patientId,
        String name,
        Integer age,
        String gender,
        String city,
        List<Condition> conditions,
        Set<RiskGroup> riskGroups,
        Instant fetchedAt
) {
}
