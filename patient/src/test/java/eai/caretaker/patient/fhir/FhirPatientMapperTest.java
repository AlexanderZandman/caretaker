package eai.caretaker.patient.fhir;

import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.RiskGroup;
import eai.caretaker.patient.fhir.mapper.FhirPatientMapper;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class FhirPatientMapperTest {

    private final JsonMapper json = JsonMapper.builder().build();
    private final FhirPatientMapper mapper =
            new FhirPatientMapper(Clock.fixed(Instant.parse("2026-12-12T10:00:00Z"), ZoneOffset.UTC));

    @Test
    void mapsPatientAndConditionsToCanonicalProfile() {
        JsonNode patient = json.readTree("""
                {
                  "resourceType": "Patient",
                  "id": "pat-anna",
                  "name": [{ "family": "de Vries", "given": ["Anna"] }],
                  "gender": "female",
                  "birthDate": "1948-03-14",
                  "address": [{ "city": "Groningen" }]
                }
                """);
        JsonNode conditions = json.readTree("""
                {
                  "resourceType": "Bundle",
                  "type": "searchset",
                  "entry": [{
                    "resource": {
                      "resourceType": "Condition",
                      "code": { "coding": [{
                        "system": "http://snomed.info/sct",
                        "code": "84114007",
                        "display": "Heart failure"
                      }]}
                    }
                  }]
                }
                """);

        PatientProfile profile = mapper.toProfile(patient, conditions);

        assertThat(profile.patientId()).isEqualTo("pat-anna");
        assertThat(profile.name()).isEqualTo("Anna de Vries");
        assertThat(profile.age()).isEqualTo(78);
        assertThat(profile.city()).isEqualTo("Groningen");
        assertThat(profile.conditions()).singleElement()
                .satisfies(c -> assertThat(c.snomedCode()).isEqualTo("84114007"));
        assertThat(profile.riskGroups()).isEqualTo(Set.of(RiskGroup.CARDIAC));
    }

    @Test
    void patientWithoutConditionsHasNoRiskGroups() {
        JsonNode patient = json.readTree("""
                { "resourceType": "Patient", "id": "pat-daan", "birthDate": "1989-09-30" }
                """);
        JsonNode emptySearch = json.readTree("""
                { "resourceType": "Bundle", "type": "searchset", "total": 0 }
                """);

        PatientProfile profile = mapper.toProfile(patient, emptySearch);

        assertThat(profile.conditions()).isEmpty();
        assertThat(profile.riskGroups()).isEmpty();
        assertThat(profile.name()).isNull();
        assertThat(profile.age()).isEqualTo(37);
    }
}
