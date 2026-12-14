package eai.caretaker.riskassessment.api;

import eai.caretaker.riskassessment.evaluation.model.RiskBaseline;
import eai.caretaker.riskassessment.evaluation.persistence.RiskBaselineStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;


@RestController
public class RiskController {

    private final RiskBaselineStore store;

    public RiskController(RiskBaselineStore store) {
        this.store = store;
    }

    @GetMapping("/baselines")
    public Collection<RiskBaseline> all() {
        return store.findAll();
    }

    @GetMapping("/baselines/{patientId}")
    public ResponseEntity<RiskBaseline> one(@PathVariable String patientId) {
        return ResponseEntity.of(store.find(patientId));
    }
}
