package com.skybonsai.api;

public record OreSaplingRegistration(boolean accepted, String message, OreSaplingDefinition definition) {
    public static OreSaplingRegistration success(OreSaplingDefinition definition) {
        return new OreSaplingRegistration(true, "registered", definition);
    }

    public static OreSaplingRegistration failure(String message) {
        return new OreSaplingRegistration(false, message, null);
    }
}
