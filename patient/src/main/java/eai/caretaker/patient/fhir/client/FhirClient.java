package eai.caretaker.patient.fhir.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.util.Optional;

@Component
public class FhirClient {

    private static final MediaType FHIR_JSON = MediaType.parseMediaType("application/fhir+json");

    private final RestClient rest;

    public FhirClient(RestClient.Builder builder, @Value("${caretaker.fhir.base-url}") String baseUrl) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));
        factory.setReadTimeout(Duration.ofSeconds(2));

        this.rest = builder
                .baseUrl(baseUrl)
                .requestFactory(factory)
                .defaultHeader("Accept", FHIR_JSON.toString())
                .build();
    }

    public Optional<JsonNode> getPatient(String patientId) {
        try {
            return Optional.ofNullable(rest.get()
                    .uri("/Patient/{id}", patientId)
                    .retrieve()
                    .body(JsonNode.class));
        } catch (HttpClientErrorException.NotFound | HttpClientErrorException.Gone e) {
            return Optional.empty();
        }
    }

    public JsonNode searchActiveConditions(String patientId) {
        return rest.get()
                .uri("/Condition?patient={id}&clinical-status=active", patientId)
                .retrieve()
                .body(JsonNode.class);
    }

    public void postTransaction(String bundleJson) {
        rest.post()
                .uri("")
                .contentType(FHIR_JSON)
                .body(bundleJson)
                .retrieve()
                .toBodilessEntity();
    }
}
