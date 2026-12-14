package eai.caretaker.patient.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import eai.caretaker.common.profile.ProfileChannels;
import eai.caretaker.common.profile.ProfileReply;
import eai.caretaker.common.profile.ProfileRequest;

import java.util.Optional;

@Component
public class PatientProfileClient {

    private static final Logger log = LoggerFactory.getLogger(PatientProfileClient.class);

    private final RabbitTemplate rabbit;

    public PatientProfileClient(RabbitTemplate rabbit) {
        this.rabbit = rabbit;
    }

    public Optional<ProfileReply> requestProfile(String patientId) {
        log.debug("Sending profile request for {}", patientId);
        ProfileReply reply = rabbit.convertSendAndReceiveAsType(
                "",
                ProfileChannels.REQUEST_QUEUE, // = point-to-point channel
                new ProfileRequest(patientId),
                new ParameterizedTypeReference<>() {
                });

        if (reply == null) {
            log.warn("No profile reply for {} within the timeout", patientId);
        }
        return Optional.ofNullable(reply);
    }
}
