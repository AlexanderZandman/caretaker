package eai.caretaker.patient.api;

import eai.caretaker.common.profile.PatientProfileUpdated;
import eai.caretaker.common.profile.ProfileReply;
import eai.caretaker.patient.fhir.PatientProfileService;
import eai.caretaker.patient.messaging.PatientEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController
public class PatientEventController {

    private static final List<String> DEMO_PATIENTS = List.of("pat-anna", "pat-henk", "pat-sanne", "pat-daan");

    private final PatientProfileService profiles;
    private final PatientEventPublisher publisher;

    public PatientEventController(PatientProfileService profiles, PatientEventPublisher publisher) {
        this.profiles = profiles;
        this.publisher = publisher;
    }

    @PostMapping("/profiles/{patientId}/publish")
    public ResponseEntity<?> publish(@PathVariable String patientId) {
        ProfileReply reply = profiles.lookup(patientId);
        return switch (reply.status()) {
            case FOUND -> ResponseEntity.accepted().body(publisher.publishProfile(reply.profile()));
            case NOT_FOUND -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(reply);
            case UNAVAILABLE -> ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(reply);
        };
    }

    @PostMapping("/profiles/publish-demo")
    public ResponseEntity<List<PatientProfileUpdated>> publishDemoPatients() {
        List<PatientProfileUpdated> published = new ArrayList<>();
        for (String id : DEMO_PATIENTS) {
            ProfileReply reply = profiles.lookup(id);
            if (reply.status() == ProfileReply.Status.FOUND) {
                published.add(publisher.publishProfile(reply.profile()));
            }
        }
        return ResponseEntity.accepted().body(published);
    }
}
