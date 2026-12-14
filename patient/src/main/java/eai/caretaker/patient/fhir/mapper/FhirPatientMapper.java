package eai.caretaker.patient.fhir.mapper;

import org.springframework.stereotype.Component;
import eai.caretaker.common.profile.Condition;
import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.RiskGroup;
import tools.jackson.databind.JsonNode;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Component
public class FhirPatientMapper {

    static final String SNOMED = "http://snomed.info/sct";

    static final Map<String, RiskGroup> RISK_GROUP_BY_SNOMED = Map.of(
            "84114007", RiskGroup.CARDIAC,      // Heart failure
            "49436004", RiskGroup.CARDIAC,      // Atrial fibrillation
            "13645005", RiskGroup.RESPIRATORY,  // COPD
            "195967001", RiskGroup.RESPIRATORY  // Asthma
    );

    private static final ZoneId LOCAL = ZoneId.of("Europe/Amsterdam");

    private final Clock clock;

    public FhirPatientMapper() {
        this(Clock.systemUTC());
    }

    public FhirPatientMapper(Clock clock) {
        this.clock = clock;
    }

    public PatientProfile toProfile(JsonNode patient, JsonNode conditionBundle) {
        List<Condition> conditions = conditions(conditionBundle);

        Set<RiskGroup> riskGroups = EnumSet.noneOf(RiskGroup.class);
        for (Condition c : conditions) {
            RiskGroup group = RISK_GROUP_BY_SNOMED.get(c.snomedCode());
            if (group != null) {
                riskGroups.add(group);
            }
        }

        return new PatientProfile(
                patient.path("id").asString(),
                name(patient),
                age(patient),
                patient.path("gender").asString(null),
                patient.path("address").path(0).path("city").asString(null),
                conditions,
                riskGroups,
                Instant.now(clock));
    }

    private String name(JsonNode patient) {
        JsonNode name = patient.path("name").path(0);
        String given = name.path("given").path(0).asString("");
        String family = name.path("family").asString("");
        String full = (given + " " + family).trim();
        return full.isEmpty() ? null : full;
    }

    private Integer age(JsonNode patient) {
        String birthDate = patient.path("birthDate").asString(null);
        if (birthDate == null || birthDate.length() < 10) {
            return null;
        }
        LocalDate today = LocalDate.now(clock.withZone(LOCAL));
        return Period.between(LocalDate.parse(birthDate.substring(0, 10)), today).getYears();
    }

    private List<Condition> conditions(JsonNode bundle) {
        List<Condition> result = new ArrayList<>();
        if (bundle == null) {
            return result;
        }
        for (JsonNode entry : bundle.path("entry")) {
            JsonNode resource = entry.path("resource");
            if (!"Condition".equals(resource.path("resourceType").asString())) {
                continue; // a search can also return OperationOutcome entries
            }
            for (JsonNode coding : resource.path("code").path("coding")) {
                if (SNOMED.equals(coding.path("system").asString())) {
                    result.add(new Condition(coding.path("code").asString(), coding.path("display").asString(null)));
                }
            }
        }
        return result;
    }
}
