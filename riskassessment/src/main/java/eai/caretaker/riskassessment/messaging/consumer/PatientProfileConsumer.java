package eai.caretaker.riskassessment.messaging.consumer;

import eai.caretaker.common.profile.PatientProfileUpdated;
import eai.caretaker.riskassessment.evaluation.model.RiskBaseline;
import eai.caretaker.riskassessment.evaluation.persistence.RiskBaselineStore;
import eai.caretaker.riskassessment.evaluation.RiskEvaluator;
import eai.caretaker.riskassessment.messaging.config.RiskMessagingConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class PatientProfileConsumer {

    private static final Logger log = LoggerFactory.getLogger(PatientProfileConsumer.class);

    private final RiskEvaluator evaluator;
    private final RiskBaselineStore store;

    public PatientProfileConsumer(RiskEvaluator evaluator, RiskBaselineStore store) {
        this.evaluator = evaluator;
        this.store = store;
    }

    @RabbitListener(queues = RiskMessagingConfig.PROFILE_QUEUE)
    public void onProfileUpdated(PatientProfileUpdated event) {
        if (event.profile() == null || event.profile().patientId() == null) {
            throw new IllegalArgumentException("PatientProfileUpdated " + event.eventId() + "no profile found");
        }

        RiskBaseline baseline = evaluator.baselineFor(event.profile(), event.occurredAt());
        if (store.save(event.eventId(), baseline)) {
            log.info("Risk baseline for {} ({}): HR warn/crit {}/{}, SpO2 warn/crit {}/{}",
                    baseline.patientId(), baseline.riskGroups(),
                    baseline.heartRateWarning(), baseline.heartRateCritical(),
                    baseline.spo2Warning(), baseline.spo2Critical());
        }
    }
}
