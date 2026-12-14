package eai.caretaker.riskassessment.evaluation.persistence;

import eai.caretaker.riskassessment.evaluation.model.RiskBaseline;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RiskBaselineStore {

    private static final Logger log = LoggerFactory.getLogger(RiskBaselineStore.class);

    private final Map<String, RiskBaseline> byPatient = new ConcurrentHashMap<>();
    private final Set<String> seenEventIds = ConcurrentHashMap.newKeySet();

    public synchronized boolean save(String eventId, RiskBaseline baseline) {
        if (!seenEventIds.add(eventId)) {
            log.info("Duplicate event {} ignored", eventId);
            return false;
        }
        RiskBaseline current = byPatient.get(baseline.patientId());
        if (current != null && current.basedOnProfileAt() != null && baseline.basedOnProfileAt() != null
                && baseline.basedOnProfileAt().isBefore(current.basedOnProfileAt())) {
            log.info("Out-of-date event {} for {} ignored", eventId, baseline.patientId());
            return false;
        }
        byPatient.put(baseline.patientId(), baseline);
        return true;
    }

    public Optional<RiskBaseline> find(String patientId) {
        return Optional.ofNullable(byPatient.get(patientId));
    }

    public Collection<RiskBaseline> findAll() {
        return byPatient.values();
    }
}
