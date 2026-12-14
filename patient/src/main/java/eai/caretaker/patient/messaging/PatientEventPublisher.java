package eai.caretaker.patient.messaging;

import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.PatientProfileUpdated;
import eai.caretaker.common.profile.ProfileChannels;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PatientEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(PatientEventPublisher.class);

    private final RabbitTemplate rabbit;

    public PatientEventPublisher(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public PatientProfileUpdated publishProfile(PatientProfile profile) {
        PatientProfileUpdated event = PatientProfileUpdated.of(profile);
        rabbit.convertAndSend(ProfileChannels.PATIENT_EVENTS_EXCHANGE, ProfileChannels.PROFILE_UPDATED_KEY, event);
        log.info("Published PatientProfileUpdated {} for {}", event.eventId(), profile.patientId());
        return event;
    }
}
