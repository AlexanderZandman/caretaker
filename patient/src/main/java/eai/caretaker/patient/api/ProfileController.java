package eai.caretaker.patient.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import eai.caretaker.patient.client.PatientProfileClient;

import java.util.Map;

/**
 * Demo-only entry point
 */
@RestController
public class ProfileController {

    private final PatientProfileClient client;

    public ProfileController(PatientProfileClient client) {
        this.client = client;
    }

    @GetMapping("/profiles/{patientId}")
    public ResponseEntity<?> profile(@PathVariable String patientId) {
        long start = System.nanoTime();
        var reply = client.requestProfile(patientId);
        long millis = (System.nanoTime() - start) / 1_000_000;

        if (reply.isEmpty()) {
            return ResponseEntity.status(HttpStatus.GATEWAY_TIMEOUT)
                    .body(Map.of("patientId", patientId, "error", "No reply from FHIR adapter", "ms", millis));
        }
        HttpStatus status = switch (reply.get().status()) {
            case FOUND -> HttpStatus.OK;
            case NOT_FOUND -> HttpStatus.NOT_FOUND;
            case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
        };
        return ResponseEntity.status(status)
                .header("X-Roundtrip-Ms", String.valueOf(millis))
                .body(reply.get());
    }
}
