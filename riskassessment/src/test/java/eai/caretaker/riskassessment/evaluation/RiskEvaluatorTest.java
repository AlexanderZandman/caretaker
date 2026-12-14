package eai.caretaker.riskassessment.evaluation;

import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.RiskGroup;
import eai.caretaker.riskassessment.evaluation.model.RiskBaseline;
import eai.caretaker.riskassessment.evaluation.persistence.RiskBaselineStore;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class RiskEvaluatorTest {

    private final RiskEvaluator evaluator = new RiskEvaluator();
    private final Instant now = Instant.parse("2026-12-14T10:00:00Z");

    @Test
    void elderlyHeartPatientGetsStricterHeartRateThresholds() {
        var anna = profile("pat-anna", 78, Set.of(RiskGroup.CARDIAC));

        RiskBaseline baseline = evaluator.baselineFor(anna, now);

        assertThat(baseline.heartRateWarning()).isEqualTo(85);
        assertThat(baseline.heartRateCritical()).isEqualTo(105);
        assertThat(baseline.spo2Warning()).isEqualTo(RiskEvaluator.DEFAULT_SPO2_WARNING);
        assertThat(baseline.reasons()).hasSize(2);
    }

    @Test
    void lungPatientGetsLowerOxygenThresholds() {
        var henk = profile("pat-henk", 71, Set.of(RiskGroup.RESPIRATORY));

        RiskBaseline baseline = evaluator.baselineFor(henk, now);

        assertThat(baseline.spo2Warning()).isEqualTo(91);
        assertThat(baseline.spo2Critical()).isEqualTo(88);
        assertThat(baseline.heartRateWarning()).isEqualTo(RiskEvaluator.DEFAULT_HR_WARNING);
    }

    @Test
    void storeIgnoresDuplicateAndOutOfDateEvents() {
        var store = new RiskBaselineStore();
        var daan = profile("pat-daan", 37, Set.of());

        assertThat(store.save("e1", evaluator.baselineFor(daan, now))).isTrue();
        assertThat(store.save("e1", evaluator.baselineFor(daan, now))).isFalse();
        assertThat(store.save("e0", evaluator.baselineFor(daan, now.minusSeconds(60)))).isFalse();
    }

    private static PatientProfile profile(String id, int age, Set<RiskGroup> groups) {
        return new PatientProfile(id, id, age, null, "Groningen", List.of(), groups, Instant.now());
    }
}
