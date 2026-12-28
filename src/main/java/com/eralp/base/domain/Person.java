package com.eralp.base.domain;

public interface Person {
    String getId();
    String getFirstName();
    String getLastName();
    String getNationalId();
    void setFirstName(String firstName);
    void setLastName(String lastName);
    void setNationalId(String nationalId);

    default String maskedNationalId() {
        String nationalId = getNationalId();
        return nationalId == null || nationalId.length() != 11 ? "—" : "•••••••" + nationalId.substring(7);
    }

    default String displayLabel() {
        return "%s %s · %s".formatted(getFirstName(), getLastName(), maskedNationalId());
    }
}
