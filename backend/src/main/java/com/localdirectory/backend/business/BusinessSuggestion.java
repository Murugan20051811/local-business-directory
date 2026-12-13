package com.localdirectory.backend.business;

public record BusinessSuggestion(String id, String name, String city) {

    public static BusinessSuggestion from(Business b) {
        return new BusinessSuggestion(
                b.getId(), b.getName(), b.getAddress() == null ? null : b.getAddress().city());
    }
}