package eai.caretaker.common.profile;

public record ProfileReply(String patientId, Status status, PatientProfile profile, String error) {

    public enum Status { FOUND, NOT_FOUND, UNAVAILABLE }

    public static ProfileReply found(PatientProfile profile) {
        return new ProfileReply(profile.patientId(), Status.FOUND, profile, null);
    }

    public static ProfileReply notFound(String patientId) {
        return new ProfileReply(patientId, Status.NOT_FOUND, null, "No such patient in FHIR");
    }

    public static ProfileReply unavailable(String patientId, String error) {
        return new ProfileReply(patientId, Status.UNAVAILABLE, null, error);
    }
}
