package com.airtribe.meditrack.interfaces;

/**
 * Contract for entities that can be searched dynamically using a text query.
 */
public interface Searchable {

    boolean matches(String query);

    default boolean containsIgnoreCase(String source, String query) {
        if (source == null || query == null) {
            return false;
        }
        return source.toLowerCase().contains(query.trim().toLowerCase());
    }
}
