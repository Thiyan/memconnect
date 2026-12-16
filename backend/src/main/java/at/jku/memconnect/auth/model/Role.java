package at.jku.memconnect.auth.model;

/** "Register as" options; ADMIN can't be chosen at registration. */
public enum Role {
    CAREGIVER,
    VOLUNTEER,
    SPECIALIST,
    PATIENT,
    ADMIN
}
