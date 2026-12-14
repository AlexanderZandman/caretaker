package eai.caretaker.patient.fhir;

import eai.caretaker.common.profile.PatientProfile;
import eai.caretaker.common.profile.ProfileReply;
import eai.caretaker.patient.fhir.client.FhirClient;
import eai.caretaker.patient.fhir.mapper.FhirPatientMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PatientProfileService {

    private static final Logger log = LoggerFactory.getLogger(PatientProfileService.class);

    private final FhirClient fhir;
    private final FhirPatientMapper mapper;
    private final Duration cacheTtl;
    private final Map<String, PatientProfile> cache = new ConcurrentHashMap<>();

    public PatientProfileService(FhirClient fhir,
                                 FhirPatientMapper mapper,
                                 @Value("${caretaker.profile.cache-ttl}") Duration cacheTtl) {
        this.fhir = fhir;
        this.mapper = mapper;
        this.cacheTtl = cacheTtl;
    }

    public ProfileReply lookup(String id) {
        PatientProfile cached = cache.get(id);
        if (cached != null && cached.fetchedAt().plus(cacheTtl).isAfter(Instant.now())) {
            log.debug("Cache hit for {}", id);
            return ProfileReply.found(cached);
        }

        try {
            Optional<JsonNode> patient = fhir.getPatient(id);
            if (patient.isEmpty()) {
                log.info("Patient {} not found in FHIR", id);
                return ProfileReply.notFound(id);
            }
            JsonNode conditions = fhir.searchActiveConditions(id);
            PatientProfile profile = mapper.toProfile(patient.get(), conditions);
            cache.put(id, profile);
            log.info("Fetched profile {} from FHIR: risk groups {}", id, profile.riskGroups());
            return ProfileReply.found(profile);

        } catch (RuntimeException e) {
            if (cached != null) {
                log.warn("FHIR unavailable, serving stale profile for {}: {}", id, e.getMessage());
                return ProfileReply.found(cached);
            }
            log.warn("FHIR unavailable for {}: {}", id, e.getMessage());
            return ProfileReply.unavailable(id, "FHIR server unavailable");
        }
    }
}
