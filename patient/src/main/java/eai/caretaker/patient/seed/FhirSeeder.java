package eai.caretaker.patient.seed;

import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import eai.caretaker.patient.fhir.client.FhirClient;

import java.nio.charset.StandardCharsets;

/** Used for the demo: uploads four synthetic patients to HAPI. */
//TODO: replace the bundle with Synthea output.
@Component
@ConditionalOnProperty(name = "caretaker.fhir.seed-on-startup", havingValue = "true")
public class FhirSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(FhirSeeder.class);
    private static final int ATTEMPTS = 24;
    private static final long WAIT_MS = 5_000;

    private final FhirClient fhir;

    public FhirSeeder(FhirClient fhir) {
        this.fhir = fhir;
    }

    @Override
    public void run(@NonNull ApplicationArguments args) throws Exception {
        String bundle = new ClassPathResource("seed/patients-bundle.json")
                .getContentAsString(StandardCharsets.UTF_8);

        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            try {
                fhir.postTransaction(bundle);
                log.info("Seeded demo patients into FHIR: pat-anna, pat-henk, pat-sanne, pat-daan");
                return;
            } catch (RestClientException e) {
                log.info("FHIR not ready yet (attempt {}/{}): {}", attempt, ATTEMPTS, e.getMessage());
                Thread.sleep(WAIT_MS);
            }
        }
        log.error("Could not seed FHIR; is the fhir container running on the configured base-url?");
    }
}
