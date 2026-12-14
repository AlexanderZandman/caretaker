package eai.caretaker.common.profile;

import java.time.Instant;
import java.util.UUID;

public record PatientProfileUpdated(String eventId, Instant occurredAt, PatientProfile profile) {

    public static PatientProfileUpdated of(PatientProfile profile) {
        return new PatientProfileUpdated(UUID.randomUUID().toString(), Instant.now(), profile);
    }
}
