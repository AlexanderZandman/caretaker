package eai.caretaker.patient.fhir.adapter;

import eai.caretaker.common.profile.ProfileChannels;
import eai.caretaker.common.profile.ProfileReply;
import eai.caretaker.common.profile.ProfileRequest;
import eai.caretaker.patient.fhir.PatientProfileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class FhirProfileAdapter {

    private static final Logger log = LoggerFactory.getLogger(FhirProfileAdapter.class);

    private final PatientProfileService profiles;

    public FhirProfileAdapter(PatientProfileService profiles) {
        this.profiles = profiles;
    }

    @RabbitListener(queues = ProfileChannels.REQUEST_QUEUE)
    public ProfileReply onProfileRequest(ProfileRequest request) {
        log.debug("Profile request received for {}", request.patientId());
        return profiles.lookup(request.patientId());
    }
}
