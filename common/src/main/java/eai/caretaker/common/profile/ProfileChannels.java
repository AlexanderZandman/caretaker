package eai.caretaker.common.profile;

public final class ProfileChannels {

    /** Request-Reply: point-to-point request queue of the FHIR adapter; replies go to reply-to. */
    public static final String REQUEST_QUEUE = "fhir.profile.request";

    /**
     * Publish-subscribe: topic exchange for events about patients. Every interested service binds
     * its own queue to it, so the patient service doesn't need to know who listens.
     */
    public static final String PATIENT_EVENTS_EXCHANGE = "patient.events";

    /** Routing key of {@link PatientProfileUpdated} events. */
    public static final String PROFILE_UPDATED_KEY = "patient.profile.updated";

    private ProfileChannels() {
    }
}
