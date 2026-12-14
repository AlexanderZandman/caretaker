package eai.caretaker.common.profile;

/** One active diagnosis, as a SNOMED CT code plus its readable name. */
public record Condition(String snomedCode, String display) {
}
